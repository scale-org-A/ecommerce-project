package com.ecommerce.backend.application.service;

import com.ecommerce.backend.domain.entity.Review;
import java.util.List;

public interface ReviewService {
    Review createReview(Long productId, Long userId, Integer starRating, String reviewText);
    List<Review> getApprovedReviewsByProduct(Long productId);
    List<Review> getAllReviews();
    Review approveReview(Long reviewId);
    void deleteReview(Long reviewId, Long userId, String role);
}