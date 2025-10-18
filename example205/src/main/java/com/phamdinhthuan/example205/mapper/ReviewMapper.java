package com.phamdinhthuan.example205.mapper;

import com.phamdinhthuan.example205.Entity.Review;
import com.phamdinhthuan.example205.dto.ReviewDTO;

public class ReviewMapper {
    public static ReviewDTO toDTO(Review review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setProductId(review.getProductId());
        dto.setName(review.getName());
        dto.setEmail(review.getEmail());
        dto.setReview(review.getReview());
        dto.setRating(review.getRating());
        // dto.setCreatedAt(review.getCreatedAt());
        // dto.setUpdatedAt(review.getUpdatedAt());
        return dto;
    }
}