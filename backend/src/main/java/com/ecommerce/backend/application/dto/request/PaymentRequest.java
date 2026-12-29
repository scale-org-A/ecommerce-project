package com.ecommerce.backend.application.dto.request;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long storeId;
    private String paymentMethod;
}