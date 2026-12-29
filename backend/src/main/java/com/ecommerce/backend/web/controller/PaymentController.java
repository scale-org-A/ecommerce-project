package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.response.PaymentResponse;
import com.ecommerce.backend.application.service.PaymentService;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    @Operation(summary = "Ödeme başlat", description = "Stripe payment intent oluştur")
    @PostMapping("/create-intent")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<PaymentResponse> createPaymentIntent(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(paymentService.createPaymentIntent(user.getId()));
    }

    @Operation(summary = "Ödemeyi onayla", description = "Sepeti temizle ve siparişi onayla")
    @PostMapping("/confirm")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<Map<String, String>> confirmPayment(
            @RequestParam String paymentIntentId,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        paymentService.confirmPayment(paymentIntentId, user.getId());
        return ResponseEntity.ok(Map.of("message", "Ödeme onaylandı, sipariş oluşturuldu"));
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }
}