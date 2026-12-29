package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.response.CartDTO;
import com.ecommerce.backend.application.service.CartService;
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

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    @Operation(summary = "Sepeti görüntüle")
    @GetMapping
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<CartDTO> getCart(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(cartService.getCart(user.getId()));
    }

    @Operation(summary = "Sepete ürün ekle")
    @PostMapping("/items")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<CartDTO> addItem(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(cartService.addItem(user.getId(), productId, quantity));
    }

    @Operation(summary = "Sepet ürün miktarı güncelle")
    @PutMapping("/items/{itemId}")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<CartDTO> updateItem(
            @PathVariable Long itemId,
            @RequestParam Integer quantity,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(cartService.updateItem(user.getId(), itemId, quantity));
    }

    @Operation(summary = "Sepetten ürün kaldır")
    @DeleteMapping("/items/{itemId}")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<CartDTO> removeItem(
            @PathVariable Long itemId,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(cartService.removeItem(user.getId(), itemId));
    }

    @Operation(summary = "Sepeti temizle")
    @DeleteMapping
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        cartService.clearCart(user.getId());
        return ResponseEntity.noContent().build();
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }
}