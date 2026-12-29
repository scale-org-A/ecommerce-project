package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.dto.request.CreateOrderItemRequest;
import com.ecommerce.backend.application.dto.request.CreateOrderRequest;
import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.exception.UnauthorizedException;
import com.ecommerce.backend.application.service.ActivityLogService;
import com.ecommerce.backend.application.service.OrderService;
import com.ecommerce.backend.domain.entity.Order;
import com.ecommerce.backend.domain.entity.OrderItem;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.entity.Shipment;
import com.ecommerce.backend.domain.entity.Store;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.domain.enums.OrderStatus;
import com.ecommerce.backend.domain.enums.ShipmentStatus;
import com.ecommerce.backend.infrastructure.repository.OrderRepository;
import com.ecommerce.backend.infrastructure.repository.ProductRepository;
import com.ecommerce.backend.infrastructure.repository.ShipmentRepository;
import com.ecommerce.backend.infrastructure.repository.StoreRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final ShipmentRepository shipmentRepository;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional
    public Order createOrder(Long userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));
        Store store = storeRepository.findById(request.getStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Mağaza bulunamadı"));

        Map<Long, Integer> quantityByProductId = new LinkedHashMap<>();
        for (CreateOrderItemRequest line : request.getItems()) {
            quantityByProductId.merge(line.getProductId(), line.getQuantity(), Integer::sum);
        }

        List<Long> productIds = new ArrayList<>(quantityByProductId.keySet());
        List<Product> products = productRepository.findByIdsWithStore(productIds);
        if (products.size() != productIds.size()) {
            throw new ResourceNotFoundException("Bazı ürünler bulunamadı veya geçersiz");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStore(store);
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentMethod("CREDIT_CARD");

        BigDecimal grandTotal = BigDecimal.ZERO;
        Map<Product, Integer> quantityByProduct = new LinkedHashMap<>();
        for (Product product : products) {
            if (!product.getStore().getId().equals(store.getId())) {
                throw new BadRequestException("Ürün seçilen mağazaya ait değil: " + product.getId());
            }
            if (Boolean.FALSE.equals(product.getIsActive()) || Boolean.TRUE.equals(product.getIsDeleted())) {
                throw new BadRequestException("Ürün satışa uygun değil: " + product.getId());
            }
            int quantity = quantityByProductId.get(product.getId());
            quantityByProduct.put(product, quantity);
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPriceSnapshot(product.getUnitPrice());
            order.getItems().add(orderItem);
            grandTotal = grandTotal.add(
                    product.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
        }
        decreaseStock(quantityByProduct);
        order.setGrandTotal(grandTotal);

        Order savedOrder = orderRepository.save(order);
        activityLogService.log("ORDER_CREATED", savedOrder.getUser().getEmail(), savedOrder.getUser().getRole().name(), "Sipariş #" + savedOrder.getId() + " oluşturuldu");
        return savedOrder;
    }

    @Override
    public Order getOrderById(Long orderId, Long userId, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı: " + orderId));

        // AV-05 önlemi: ADMIN hepsini görebilir, diğerleri sadece kendine aiti
        if (!role.equals("ROLE_ADMIN") && !order.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Bu siparişi görme yetkiniz yok");
        }

        return order;
    }

    @Override
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    public List<Order> getOrdersByStore(Long storeId) {
        return orderRepository.findByStoreId(storeId);
    }

    @Override
    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus status, Long storeId, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı: " + orderId));

        // AV-05 önlemi: CORPORATE sadece kendi mağazasının siparişini güncelleyebilir
        if (role.equals("ROLE_CORPORATE") && !order.getStore().getId().equals(storeId)) {
            throw new UnauthorizedException("Bu siparişi güncelleme yetkiniz yok");
        }

        if (!"ROLE_ADMIN".equals(role)) {
            assertAllowedStatusTransition(order.getStatus(), status);
        }

        if (status == OrderStatus.CANCELLED) {
            Order orderWithItems = orderRepository
                    .findByIdWithItemsAndProducts(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı: " + orderId));
            restoreStockForOrder(orderWithItems);
        }

        order.setStatus(status);
        Order savedOrder = orderRepository.save(order);
        String actorRole = role == null ? "UNKNOWN"
                : (role.startsWith("ROLE_") ? role.substring(5) : role);
        activityLogService.log("ORDER_STATUS_UPDATED", savedOrder.getUser().getEmail(), actorRole,
                "Sipariş #" + orderId + " durumu güncellendi: " + status.name());
        return savedOrder;
    }

    @Override
    @Transactional
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository
                .findByIdWithItemsAndProducts(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı: " + orderId));

        // AV-05 önlemi: sadece kendi siparişini iptal edebilir
        if (!order.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Bu siparişi iptal etme yetkiniz yok");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new com.ecommerce.backend.application.exception.BadRequestException(
                "Sadece beklemedeki siparişler iptal edilebilir");
        }

        restoreStockForOrder(order);
        order.setStatus(OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);
        activityLogService.log("ORDER_CANCELLED", savedOrder.getUser().getEmail(), savedOrder.getUser().getRole().name(),
                "Sipariş #" + savedOrder.getId() + " iptal edildi");
        return savedOrder;
    }

    @Override
    @Transactional
    public void updateShipment(Long orderId, Map<String, String> shipmentData, Long storeId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı: " + orderId));
        if (!order.getStore().getId().equals(storeId)) {
            throw new UnauthorizedException("Bu sipariş size ait değil");
        }
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElse(new Shipment());
        shipment.setOrder(order);
        shipment.setTrackingNumber(shipmentData.get("trackingNumber"));
        shipment.setCarrier(shipmentData.get("carrier"));
        shipment.setModeOfShipment(shipmentData.get("modeOfShipment"));
        shipment.setWarehouseBlock(shipmentData.get("warehouseBlock"));
        shipment.setStatus(ShipmentStatus.SHIPPED);
        shipmentRepository.save(shipment);
        order.setStatus(OrderStatus.SHIPPED);
        orderRepository.save(order);
    }

    @Override
    public void decreaseStock(Map<Product, Integer> quantityByProduct) {
        if (quantityByProduct == null || quantityByProduct.isEmpty()) {
            return;
        }
        for (Map.Entry<Product, Integer> entry : quantityByProduct.entrySet()) {
            Product product = entry.getKey();
            Integer quantity = entry.getValue();
            if (quantity == null || quantity <= 0) {
                continue;
            }
            if (product.getStockQuantity() < quantity) {
                throw new BadRequestException("Yetersiz stok");
            }
            product.setStockQuantity(product.getStockQuantity() - quantity);
        }
    }

    private static void restoreStockForOrder(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return;
        }
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
    }

    /**
     * Mağaza / admin panelinden manuel statü güncellemeleri için basit geçiş kuralları (ADMIN muaf).
     */
    private static void assertAllowedStatusTransition(OrderStatus from, OrderStatus to) {
        if (from == to) {
            return;
        }
        if (from == OrderStatus.CANCELLED || from == OrderStatus.DELIVERED) {
            throw new BadRequestException("Bu siparişin durumu artık değiştirilemez: " + from);
        }
        Set<OrderStatus> allowed = switch (from) {
            case PENDING -> EnumSet.of(OrderStatus.CONFIRMED, OrderStatus.SHIPPED, OrderStatus.CANCELLED);
            case CONFIRMED -> EnumSet.of(OrderStatus.SHIPPED, OrderStatus.DELIVERED, OrderStatus.CANCELLED);
            case SHIPPED -> EnumSet.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED);
            default -> EnumSet.noneOf(OrderStatus.class);
        };
        if (!allowed.contains(to)) {
            throw new BadRequestException("Geçersiz durum geçişi: " + from + " → " + to);
        }
    }
}
