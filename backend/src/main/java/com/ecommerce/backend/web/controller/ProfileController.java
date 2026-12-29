package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.response.OrderDTO;
import com.ecommerce.backend.application.dto.response.ReviewDTO;
import com.ecommerce.backend.application.dto.response.UserDTO;
import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.domain.entity.ActivityLog;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.domain.enums.Role;
import com.ecommerce.backend.infrastructure.repository.ActivityLogRepository;
import com.ecommerce.backend.infrastructure.repository.CartRepository;
import com.ecommerce.backend.infrastructure.repository.CustomerProfileRepository;
import com.ecommerce.backend.infrastructure.repository.OrderRepository;
import com.ecommerce.backend.infrastructure.repository.RefreshTokenRepository;
import com.ecommerce.backend.infrastructure.repository.ReturnRepository;
import com.ecommerce.backend.infrastructure.repository.ReviewRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final ActivityLogRepository activityLogRepository;
    private final MapperService mapperService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CartRepository cartRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final ReturnRepository returnRepository;

    @Operation(summary = "Profil bilgilerini getir")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO> getProfile(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toUserDTO(user));
    }

    @Operation(summary = "Profil güncelle")
    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO> updateProfile(
            @RequestBody Map<String, String> updates, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (updates.containsKey("firstName")) {
            user.setFirstName(updates.get("firstName"));
        }
        if (updates.containsKey("lastName")) {
            user.setLastName(updates.get("lastName"));
        }
        if (updates.containsKey("phone")) {
            user.setPhone(updates.get("phone"));
        }
        if (updates.containsKey("address")) {
            user.setAddress(updates.get("address"));
        }
        if (updates.containsKey("city")) {
            user.setCity(updates.get("city"));
        }
        if (updates.containsKey("country")) {
            user.setCountry(updates.get("country"));
        }
        return ResponseEntity.ok(mapperService.toUserDTO(userRepository.save(user)));
    }

    @Operation(summary = "Şifre değiştir")
    @PutMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestBody Map<String, String> request, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (!passwordEncoder.matches(request.get("currentPassword"), user.getPasswordHash())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mevcut şifre hatalı"));
        }
        user.setPasswordHash(passwordEncoder.encode(request.get("newPassword")));
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Şifre güncellendi"));
    }

    @Operation(summary = "Sipariş geçmişi")
    @GetMapping("/orders")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<List<OrderDTO>> getOrderHistory(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
                orderRepository.findByUserId(user.getId()).stream()
                        .map(mapperService::toOrderDTO)
                        .collect(Collectors.toList()));
    }

    @Operation(summary = "Yaptığım yorumlar")
    @GetMapping("/reviews")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<List<ReviewDTO>> getMyReviews(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
                reviewRepository.findByUserId(user.getId()).stream()
                        .map(mapperService::toReviewDTO)
                        .collect(Collectors.toList()));
    }

    @Operation(summary = "Mağazama yapılan yorumlar")
    @GetMapping("/store-reviews")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<ReviewDTO>> getStoreReviews(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
                reviewRepository.findByStoreId(user.getStore().getId()).stream()
                        .map(mapperService::toReviewDTO)
                        .collect(Collectors.toList()));
    }

    @Operation(summary = "Mağazanın müşterilerini listele")
    @GetMapping("/store/customers")
    @PreAuthorize("hasRole('CORPORATE')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<Map<String, Object>>> getStoreCustomers(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Long storeId = user.getStore().getId();

        List<User> customers = orderRepository.findCustomersByStoreId(storeId);

        List<Map<String, Object>> result = customers.stream().map(customer -> {
            Map<String, Object> dto = new LinkedHashMap<>();
            dto.put("id", customer.getId());
            dto.put("email", customer.getEmail());
            dto.put("firstName", customer.getFirstName());
            dto.put("lastName", customer.getLastName());
            dto.put("gender", customer.getGender());
            dto.put("city", customer.getCity());
            dto.put("country", customer.getCountry());

            List<Object[]> stats = orderRepository.getCustomerStatsForStore(customer.getId(), storeId);
            if (!stats.isEmpty()) {
                Object[] row = stats.get(0);
                dto.put("totalOrders", row[0]);
                dto.put("totalSpent", row[1]);
                dto.put("lastOrderDate", row[2]);
            } else {
                dto.put("totalOrders", 0);
                dto.put("totalSpent", 0.0);
                dto.put("lastOrderDate", null);
            }

            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Mağaza activity logları")
    @GetMapping("/store/activity")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<ActivityLog>> getStoreActivity(Authentication authentication) {
        getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
                activityLogRepository.findByRoleOrderByCreatedAtDesc("INDIVIDUAL")
                        .stream()
                        .filter(log -> log.getDetails() != null
                                && (log.getDetails().contains("Sipariş")
                                || log.getDetails().contains("sepete")))
                        .limit(50)
                        .collect(Collectors.toList())
        );
    }

    @Operation(summary = "Kendi aktivitelerimi listele")
    @GetMapping("/activity")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ActivityLog>> getMyActivity(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
                activityLogRepository.findByUserEmailOrderByCreatedAtDesc(user.getEmail())
        );
    }

    @Operation(summary = "Hesabı sil")
    @DeleteMapping
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public ResponseEntity<Map<String, String>> deleteAccount(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (user.getRole() != Role.INDIVIDUAL) {
            throw new BadRequestException("Sadece bireysel kullanıcılar hesabını silebilir");
        }
        refreshTokenRepository.deleteByUser(user);
        activityLogRepository.deleteByUserEmail(user.getEmail());
        cartRepository.deleteByUserId(user.getId());
        customerProfileRepository.deleteByUserId(user.getId());
        returnRepository.deleteByUserId(user.getId());
        reviewRepository.deleteByUserId(user.getId());
        orderRepository.deleteByUserId(user.getId());
        userRepository.delete(user);
        return ResponseEntity.ok(Map.of("message", "Hesabınız silindi"));
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }
}
