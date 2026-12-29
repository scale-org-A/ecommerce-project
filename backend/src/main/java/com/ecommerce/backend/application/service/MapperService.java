package com.ecommerce.backend.application.service;

import com.ecommerce.backend.application.dto.response.*;
import com.ecommerce.backend.domain.entity.*;
import com.ecommerce.backend.infrastructure.repository.CustomerProfileRepository;
import com.ecommerce.backend.infrastructure.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class MapperService {

    private final CustomerProfileRepository customerProfileRepository;
    private final OrderRepository orderRepository;

    public MapperService(CustomerProfileRepository customerProfileRepository, OrderRepository orderRepository) {
        this.customerProfileRepository = customerProfileRepository;
        this.orderRepository = orderRepository;
    }

    public UserDTO toUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setGender(user.getGender());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPhone(user.getPhone());
        dto.setAddress(user.getAddress());
        dto.setCity(user.getCity());
        dto.setCountry(user.getCountry());
        dto.setCreatedAt(user.getCreatedAt());

        customerProfileRepository.findByUserId(user.getId()).ifPresent(profile -> {
            dto.setTotalSpent(profile.getTotalSpend());
            dto.setMembershipType(profile.getMembershipType());
        });

        List<Order> orders = orderRepository.findByUserId(user.getId());
        dto.setTotalOrders(orders.size());
        if (!orders.isEmpty()) {
            orders.stream()
                    .max(Comparator.comparing(Order::getCreatedAt))
                    .ifPresent(o -> dto.setLastOrderDate(o.getCreatedAt().toString()));
        }

        return dto;
    }

    public StoreDTO toStoreDTO(Store store) {
        StoreDTO dto = new StoreDTO();
        dto.setId(store.getId());
        dto.setName(store.getName());
        dto.setStatus(store.getStatus());
        if (store.getOwner() != null) {
            dto.setOwnerId(store.getOwner().getId());
            dto.setOwnerEmail(store.getOwner().getEmail());
        }
        dto.setCreatedAt(store.getCreatedAt());
        return dto;
    }

    public CategoryDTO toCategoryDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setSlug(category.getSlug());
        if (category.getParent() != null) {
            dto.setParentId(category.getParent().getId());
            dto.setParentName(category.getParent().getName());
        }
        return dto;
    }

    public ProductDTO toProductDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setSku(product.getSku());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setUnitPrice(product.getUnitPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setIsActive(product.getIsActive());
        dto.setStoreId(product.getStore().getId());
        dto.setStoreName(product.getStore().getName());
        dto.setCategoryId(product.getCategory() != null ? product.getCategory().getId() : null);
        dto.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : null);
        dto.setCreatedAt(product.getCreatedAt());
        return dto;
    }

    public OrderDTO toOrderDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setUserEmail(order.getUser().getEmail());
        dto.setStoreId(order.getStore().getId());
        dto.setStoreName(order.getStore().getName());
        dto.setStatus(order.getStatus().name());
        dto.setGrandTotal(order.getGrandTotal());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setItems(order.getItems().stream()
            .map(this::toOrderItemDTO)
            .collect(java.util.stream.Collectors.toList()));
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }

    public OrderItemDTO toOrderItemDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setProductSku(item.getProduct().getSku());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPriceSnapshot(item.getUnitPriceSnapshot());
        dto.setTotalPrice(item.getUnitPriceSnapshot().multiply(BigDecimal.valueOf(item.getQuantity())));
        return dto;
    }

    public ReviewDTO toReviewDTO(Review review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setUserId(review.getUser().getId());
        dto.setUserEmail(review.getUser().getEmail());
        dto.setUserFirstName(review.getUser().getFirstName());
        dto.setUserLastName(review.getUser().getLastName());
        dto.setProductId(review.getProduct().getId());
        dto.setProductName(review.getProduct().getName());
        dto.setStarRating(review.getStarRating());
        dto.setReviewText(review.getReviewText());
        dto.setHelpfulVotes(review.getHelpfulVotes());
        dto.setIsApproved(review.getIsApproved());
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }

    public CartItemDTO toCartItemDTO(CartItem item) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setStoreId(item.getProduct().getStore().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setProductSku(item.getProduct().getSku());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        return dto;
    }

    public CartDTO toCartDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUser().getId());
        dto.setItems(cart.getItems().stream().map(this::toCartItemDTO).collect(java.util.stream.Collectors.toList()));
        dto.setGrandTotal(cart.getItems().stream()
            .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        return dto;
    }

    public ReturnDTO toReturnDTO(Return returnEntity) {
        ReturnDTO dto = new ReturnDTO();
        dto.setId(returnEntity.getId());
        dto.setOrderId(returnEntity.getOrder().getId());
        dto.setUserId(returnEntity.getUser().getId());
        dto.setUserEmail(returnEntity.getUser().getEmail());
        dto.setCustomerFirstName(returnEntity.getUser().getFirstName());
        dto.setCustomerLastName(returnEntity.getUser().getLastName());
        dto.setStoreName(returnEntity.getOrder().getStore().getName());
        dto.setReason(returnEntity.getReason());
        dto.setStatus(returnEntity.getStatus().name());
        dto.setRefundAmount(returnEntity.getRefundAmount());
        dto.setNotes(returnEntity.getNotes());
        dto.setRequestedAt(returnEntity.getRequestedAt());
        dto.setResolvedAt(returnEntity.getResolvedAt());
        return dto;
    }
}
