package com.ecommerce.backend.application.service;

import com.ecommerce.backend.application.dto.request.CreateOrderRequest;
import com.ecommerce.backend.domain.entity.Order;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.enums.OrderStatus;
import java.util.List;
import java.util.Map;

public interface OrderService {
    Order createOrder(Long userId, CreateOrderRequest request);
    Order getOrderById(Long orderId, Long userId, String role);
    List<Order> getOrdersByUser(Long userId);
    List<Order> getOrdersByStore(Long storeId);
    Order updateOrderStatus(Long orderId, OrderStatus status, Long storeId, String role);
    Order cancelOrder(Long orderId, Long userId);
    void updateShipment(Long orderId, Map<String, String> shipmentData, Long storeId);
    void decreaseStock(Map<Product, Integer> quantityByProduct);
}