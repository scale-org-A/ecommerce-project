package com.ecommerce.backend.application.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ReturnDTO {
    private Long id;
    private Long orderId;
    private Long userId;
    private String userEmail;
    private String customerFirstName;
    private String customerLastName;
    private String storeName;
    private String reason;
    private String status;
    private BigDecimal refundAmount;
    private String notes;
    private LocalDateTime requestedAt;
    private LocalDateTime resolvedAt;
}
