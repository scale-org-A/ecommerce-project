package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.request.CreateOrderRequest;
import com.ecommerce.backend.application.dto.response.OrderDTO;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.application.service.OrderService;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.domain.enums.OrderStatus;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;
    private final MapperService mapperService;

    @Operation(summary = "Sipariş oluştur", description = "Sadece INDIVIDUAL rolü")
    @PostMapping
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<OrderDTO> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toOrderDTO(
            orderService.createOrder(user.getId(), request)
        ));
    }

    @Operation(summary = "Sipariş detayı getir")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderDTO> getOrder(
            @PathVariable Long id,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(mapperService.toOrderDTO(
            orderService.getOrderById(id, user.getId(), role)
        ));
    }

    @Operation(summary = "Kendi siparişlerimi listele")
    @GetMapping("/my")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<List<OrderDTO>> getMyOrders(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
            orderService.getOrdersByUser(user.getId())
                .stream()
                .map(mapperService::toOrderDTO)
                .collect(Collectors.toList())
        );
    }

    @Operation(summary = "Mağazanın siparişlerini listele", description = "Sadece CORPORATE rolü")
    @GetMapping("/store")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<OrderDTO>> getStoreOrders(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
            orderService.getOrdersByStore(user.getStore().getId())
                .stream()
                .map(mapperService::toOrderDTO)
                .collect(Collectors.toList())
        );
    }

    @Operation(summary = "Sipariş durumu güncelle")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('CORPORATE', 'ADMIN')")
    public ResponseEntity<OrderDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        Long storeId = user.getStore() != null ? user.getStore().getId() : null;
        return ResponseEntity.ok(mapperService.toOrderDTO(
            orderService.updateOrderStatus(id, status, storeId, role)
        ));
    }

    @Operation(summary = "Sipariş iptal et")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<OrderDTO> cancelOrder(
            @PathVariable Long id,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toOrderDTO(
            orderService.cancelOrder(id, user.getId())
        ));
    }

    @Operation(summary = "Kargo bilgisi gir", description = "Sadece CORPORATE rolü")
    @PutMapping("/{id}/shipment")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<Map<String, String>> updateShipment(
            @PathVariable Long id,
            @RequestBody Map<String, String> shipmentData,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        orderService.updateShipment(id, shipmentData, user.getStore().getId());
        return ResponseEntity.ok(Map.of("message", "Kargo bilgisi güncellendi"));
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }
}