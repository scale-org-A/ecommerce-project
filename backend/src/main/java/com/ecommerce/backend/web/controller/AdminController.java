package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.response.StoreDTO;
import com.ecommerce.backend.application.dto.response.UserDTO;
import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.service.ActivityLogService;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.domain.entity.ActivityLog;
import com.ecommerce.backend.domain.entity.Store;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.infrastructure.repository.ActivityLogRepository;
import com.ecommerce.backend.infrastructure.repository.StoreRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.ecommerce.backend.domain.enums.Role;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "Admin", description = "Sadece Admin endpointler")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final MapperService mapperService;
    private final ActivityLogService activityLogService;
    private final ActivityLogRepository activityLogRepository;

    @Operation(summary = "Tüm kullanıcıları listele")
    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userRepository.findAll()
                .stream()
                .filter(u -> u.getRole() == Role.INDIVIDUAL)
                .map(mapperService::toUserDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Kullanıcı detayı")
    @GetMapping("/users/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + id));
        return ResponseEntity.ok(mapperService.toUserDTO(user));
    }

    @Operation(summary = "Kullanıcı askıya al")
    @PutMapping("/users/{id}/suspend")
    public ResponseEntity<Map<String, String>> suspendUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + id));
        if (!user.getEmail().startsWith("[SUSPENDED]")) {
            user.setEmail("[SUSPENDED]" + user.getEmail());
            userRepository.save(user);
        }
        return ResponseEntity.ok(Map.of("message", "Kullanıcı askıya alındı"));
    }

    @Operation(summary = "Kullanıcı aktive et")
    @PutMapping("/users/{id}/activate")
    public ResponseEntity<Map<String, String>> activateUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + id));
        if (user.getEmail().startsWith("[SUSPENDED]")) {
            user.setEmail(user.getEmail().replace("[SUSPENDED]", ""));
            userRepository.save(user);
        }
        return ResponseEntity.ok(Map.of("message", "Kullanıcı aktive edildi"));
    }

    @Operation(summary = "Kullanıcı sil")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + id));
        userRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Kullanıcı silindi"));
    }

    @Operation(summary = "Tüm mağazaları listele")
    @GetMapping("/stores")
    @Transactional(readOnly = true)
    public ResponseEntity<List<StoreDTO>> getAllStores() {
        List<StoreDTO> stores = storeRepository.findAllWithOwner()
                .stream()
                .map(mapperService::toStoreDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(stores);
    }

    @Operation(summary = "Store detayı")
    @GetMapping("/stores/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<StoreDTO> getStoreById(@PathVariable Long id) {
        Store store = storeRepository.findByIdWithOwner(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mağaza bulunamadı: " + id));
        return ResponseEntity.ok(mapperService.toStoreDTO(store));
    }

    @Operation(summary = "Mağaza durumu güncelle")
    @PutMapping("/stores/{id}/status")
    public ResponseEntity<StoreDTO> updateStoreStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        Store store = storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mağaza bulunamadı: " + id));
        store.setStatus(status);
        return ResponseEntity.ok(mapperService.toStoreDTO(storeRepository.save(store)));
    }

    @Operation(summary = "Platform analitikleri")
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        long totalUsers = userRepository.count();
        long totalStores = storeRepository.count();
        return ResponseEntity.ok(Map.of(
                "totalUsers", totalUsers,
                "totalStores", totalStores
        ));
    }

    @Operation(summary = "Activity logları listele")
    @GetMapping("/audit-logs")
    public ResponseEntity<List<ActivityLog>> getAuditLogs() {
        return ResponseEntity.ok(activityLogService.getRecentLogs());
    }

    @Operation(summary = "Corporate activity logları")
    @GetMapping("/audit-logs/corporate")
    public ResponseEntity<List<ActivityLog>> getCorporateAuditLogs() {
        return ResponseEntity.ok(activityLogRepository.findByRoleOrderByCreatedAtDesc("CORPORATE"));
    }

    @Operation(summary = "Individual activity logları")
    @GetMapping("/audit-logs/individual")
    public ResponseEntity<List<ActivityLog>> getIndividualAuditLogs() {
        return ResponseEntity.ok(activityLogRepository.findByRoleOrderByCreatedAtDesc("INDIVIDUAL"));
    }

    @Operation(summary = "Role bazlı activity logları")
    @GetMapping("/audit-logs/{role}")
    public ResponseEntity<List<ActivityLog>> getAuditLogsByRole(@PathVariable String role) {
        return ResponseEntity.ok(activityLogRepository.findByRoleOrderByCreatedAtDesc(role));
    }
}
