package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.response.ReviewDTO;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.application.service.ReviewService;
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

@Tag(name = "Reviews", description = "Ürün yorumları yönetimi")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;
    private final MapperService mapperService;

    @Operation(summary = "Ürünün onaylı yorumlarını listele")
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ReviewDTO>> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(reviewService.getApprovedReviewsByProduct(productId)
                .stream().map(mapperService::toReviewDTO).collect(Collectors.toList()));
    }

    @Operation(summary = "Yorum yaz", description = "Sadece INDIVIDUAL rolü")
    @PostMapping
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<ReviewDTO> createReview(
            @RequestParam Long productId,
            @RequestParam Integer starRating,
            @RequestParam String reviewText,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toReviewDTO(
                reviewService.createReview(productId, user.getId(), starRating, reviewText)));
    }

    @Operation(summary = "Yorum sil")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        reviewService.deleteReview(id, user.getId(), role);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Yorumu onayla", description = "Sadece ADMIN rolü")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReviewDTO> approveReview(@PathVariable Long id) {
        return ResponseEntity.ok(mapperService.toReviewDTO(reviewService.approveReview(id)));
    }

    @Operation(summary = "Tüm yorumları listele", description = "Sadece ADMIN rolü")
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReviewDTO>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews()
                .stream().map(mapperService::toReviewDTO).collect(Collectors.toList()));
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }
}
