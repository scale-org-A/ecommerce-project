package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.request.ApproveReturnRequest;
import com.ecommerce.backend.application.dto.response.ReturnDTO;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.application.service.ReturnService;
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

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Returns", description = "İade yönetimi")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/returns")
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnService returnService;
    private final UserRepository userRepository;
    private final MapperService mapperService;

    @Operation(summary = "İade talebi oluştur")
    @PostMapping
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<ReturnDTO> createReturn(
            @RequestParam Long orderId,
            @RequestParam String reason,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toReturnDTO(
                returnService.createReturn(orderId, user.getId(), reason)));
    }

    @Operation(summary = "Kendi iadelerimi listele")
    @GetMapping("/my")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<List<ReturnDTO>> getMyReturns(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(returnService.getReturnsByUser(user.getId())
                .stream().map(mapperService::toReturnDTO).collect(Collectors.toList()));
    }

    @Operation(summary = "Mağazanın iadelerini listele")
    @GetMapping("/store")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<ReturnDTO>> getStoreReturns(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(returnService.getReturnsByStore(user.getStore().getId())
                .stream().map(mapperService::toReturnDTO).collect(Collectors.toList()));
    }

    @Operation(summary = "İade detayı")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReturnDTO> getReturn(
            @PathVariable Long id,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(mapperService.toReturnDTO(
                returnService.getReturnById(id, user.getId(), role)));
    }

    @Operation(summary = "İadeyi onayla")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<ReturnDTO> approveReturn(
            @PathVariable Long id,
            @RequestBody(required = false) ApproveReturnRequest body,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toReturnDTO(
                returnService.approveReturn(id, user.getStore().getId(), body)));
    }

    @Operation(summary = "İadeyi reddet")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<ReturnDTO> rejectReturn(
            @PathVariable Long id,
            @RequestParam String notes,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toReturnDTO(
                returnService.rejectReturn(id, notes, user.getStore().getId())));
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }
}
