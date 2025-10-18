package com.phamdinhthuan.example205.service;

import com.phamdinhthuan.example205.dto.ReviewDTO;
import java.util.List;

public interface ReviewService {
    List<ReviewDTO> getReviewsByProductId(Integer productId);
    Double getAverageRating(Integer productId);
    Long getTotalReviews(Integer productId);
}