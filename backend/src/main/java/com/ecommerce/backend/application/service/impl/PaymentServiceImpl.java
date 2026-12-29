package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.dto.response.PaymentResponse;
import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.service.ActivityLogService;
import com.ecommerce.backend.application.service.OrderService;
import com.ecommerce.backend.application.service.PaymentService;
import com.ecommerce.backend.domain.entity.CartItem;
import com.ecommerce.backend.domain.entity.Order;
import com.ecommerce.backend.domain.entity.OrderItem;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.entity.Store;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.domain.enums.OrderStatus;
import com.ecommerce.backend.infrastructure.repository.CartRepository;
import com.ecommerce.backend.infrastructure.repository.OrderRepository;
import com.ecommerce.backend.infrastructure.repository.StoreRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    @Value("${stripe.secret-key:}")
    private String stripeSecretKey;

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final ActivityLogService activityLogService;
    private final OrderService orderService;

    @Override
    @Transactional
    public PaymentResponse createPaymentIntent(Long userId) {
        var cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new BadRequestException("Sepet bulunamadı"));

        List<CartItem> lineItems = new ArrayList<>(cart.getItems());
        if (lineItems.isEmpty()) {
            throw new BadRequestException("Sepet boş");
        }

        if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
            throw new BadRequestException("Stripe yapılandırılmamış");
        }

        BigDecimal total = lineItems.stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Mağazalara göre grupla — metadata için
        Map<Long, List<CartItem>> itemsByStore = lineItems.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getStore().getId()));

        String storeIdsMeta = itemsByStore.keySet().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(total.multiply(BigDecimal.valueOf(100)).longValue())
                    .setCurrency("gbp")
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build())
                    .putMetadata("userId", String.valueOf(userId))
                    .putMetadata("storeIds", storeIdsMeta)
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            double amount = BigDecimal.valueOf(paymentIntent.getAmount())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    .doubleValue();

            return new PaymentResponse(
                    paymentIntent.getClientSecret(),
                    paymentIntent.getId(),
                    amount
            );

        } catch (StripeException e) {
            throw new BadRequestException("Ödeme başlatılamadı: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void confirmPayment(String paymentIntentId, Long userId) {
        if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
            throw new BadRequestException("Stripe yapılandırılmamış");
        }

        PaymentIntent paymentIntent;
        try {
            paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        } catch (StripeException e) {
            throw new BadRequestException("Ödeme bilgisi alınamadı: " + e.getMessage());
        }

        if (!"succeeded".equals(paymentIntent.getStatus())) {
            throw new BadRequestException("Ödeme henüz tamamlanmadı. Durum: " + paymentIntent.getStatus());
        }

        // Kullanıcıyı ve sepeti al
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));

        var cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new BadRequestException("Sepet bulunamadı"));

        List<CartItem> lineItems = new ArrayList<>(cart.getItems());
        if (lineItems.isEmpty()) {
            throw new BadRequestException("Sepet boş");
        }

        // Mağazalara göre grupla ve siparişleri oluştur
        Map<Long, List<CartItem>> itemsByStore = lineItems.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getStore().getId()));

        List<Order> savedOrders = new ArrayList<>();

        for (Map.Entry<Long, List<CartItem>> entry : itemsByStore.entrySet()) {
            Store store = storeRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Mağaza bulunamadı"));

            BigDecimal storeTotal = entry.getValue().stream()
                    .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Order order = new Order();
            order.setUser(user);
            order.setStore(store);
            order.setStatus(OrderStatus.CONFIRMED);
            order.setGrandTotal(storeTotal);
            order.setPaymentMethod("STRIPE");

            for (CartItem cartItem : entry.getValue()) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProduct(cartItem.getProduct());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setUnitPriceSnapshot(cartItem.getUnitPrice());
                order.getItems().add(orderItem);
            }

            savedOrders.add(orderRepository.save(order));

            Map<Product, Integer> quantityByProduct = new LinkedHashMap<>();
            for (CartItem cartItem : entry.getValue()) {
                Product product = cartItem.getProduct();
                Integer existingQty = quantityByProduct.get(product);
                int totalQty = (existingQty == null ? 0 : existingQty) + cartItem.getQuantity();
                quantityByProduct.put(product, totalQty);
            }
            orderService.decreaseStock(quantityByProduct);
        }

        activityLogService.log("PAYMENT_CONFIRMED", user.getEmail(), "INDIVIDUAL",
                "Ödeme onaylandı, siparişler: " + savedOrders.stream()
                        .map(Order::getId)
                        .map(String::valueOf)
                        .collect(Collectors.joining(", ")));

        clearCart(userId);
    }

    private void clearCart(Long userId) {
        cartRepository.findCartIdByUserId(userId).ifPresent(cartRepository::deleteAllByCartId);
    }
}
