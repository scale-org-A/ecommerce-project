package com.ecommerce.backend.application.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewDTO {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userFirstName;
    private String userLastName;
    private Long productId;
    private String productName;
    private Integer starRating;
    private String reviewText;
    private Integer helpfulVotes;
    private Boolean isApproved;
    private LocalDateTime createdAt;
}
