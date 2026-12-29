package com.ecommerce.backend.application.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO {
    private Long id;
    private Long userId;
    private String userEmail;
    private Long storeId;
    private String storeName;
    private String status;
    private BigDecimal grandTotal;
    private String paymentMethod;
    private List<OrderItemDTO> items;
    private LocalDateTime createdAt;
}
