package com.ecommerce.backend.application.service;

import com.ecommerce.backend.application.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse createPaymentIntent(Long userId);
    void confirmPayment(String paymentIntentId, Long userId);
}
