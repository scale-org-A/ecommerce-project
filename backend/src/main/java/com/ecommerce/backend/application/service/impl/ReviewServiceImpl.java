package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.exception.UnauthorizedException;
import com.ecommerce.backend.application.service.ActivityLogService;
import com.ecommerce.backend.application.service.ReviewService;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.entity.Review;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.infrastructure.repository.OrderRepository;
import com.ecommerce.backend.infrastructure.repository.ProductRepository;
import com.ecommerce.backend.infrastructure.repository.ReviewRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    /** ADMIN rolü logları bireysel activity listesine düşmesin diye sabit denetim adresi. */
    private static final String PLATFORM_AUDIT_EMAIL = "audit@platform.internal";

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ActivityLogService activityLogService;

    // AV-04 önlemi: HTML taglerini temizle
    private String sanitize(String input) {
        if (input == null) return null;
        return input
                .replaceAll("<[^>]*>", "")
                .replaceAll("&", "&amp;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&#x27;")
                .replaceAll("/", "&#x2F;");
    }

    @Override
    public Review createReview(Long productId, Long userId, Integer starRating, String reviewText) {
        if (starRating < 1 || starRating > 5) {
            throw new BadRequestException("Puan 1 ile 5 arasında olmalı");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + productId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));

        // Kullanıcı bu ürünü satın almış mı kontrol et
        boolean hasPurchased = orderRepository.existsByUserIdAndProductId(userId, productId);
        if (!hasPurchased) {
            throw new BadRequestException("Sadece satın aldığınız ürünlere yorum yapabilirsiniz");
        }

        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setStarRating(starRating);
        // AV-04 önlemi: review text sanitize ediliyor
        review.setReviewText(sanitize(reviewText));
        review.setIsApproved(true);

        Review savedReview = reviewRepository.save(review);
        String reviewDetails = "Yorum yapıldı: " + product.getName() + " - " + starRating + " yıldız";
        String storeOwnerEmail = product.getStore().getOwner().getEmail();
        String adminDetails = reviewDetails + " (yorumlayan: " + user.getEmail() + ")";

        activityLogService.log("REVIEW_CREATED", user.getEmail(), "INDIVIDUAL", reviewDetails);
        activityLogService.log("REVIEW_CREATED", storeOwnerEmail, "CORPORATE", reviewDetails);
        activityLogService.log("REVIEW_CREATED", PLATFORM_AUDIT_EMAIL, "ADMIN", adminDetails);
        return savedReview;
    }

    @Override
    public List<Review> getApprovedReviewsByProduct(Long productId) {
        return reviewRepository.findByProductIdAndIsApprovedTrue(productId);
    }

    @Override
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Override
    public Review approveReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Yorum bulunamadı: " + reviewId));
        review.setIsApproved(true);
        return reviewRepository.save(review);
    }

    @Override
    public void deleteReview(Long reviewId, Long userId, String role) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Yorum bulunamadı: " + reviewId));

        // Sadece kendi yorumunu silebilir, ADMIN hepsini silebilir
        if (!role.equals("ROLE_ADMIN") && !review.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Bu yorumu silme yetkiniz yok");
        }

        reviewRepository.delete(review);
    }
}