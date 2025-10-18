package com.phamdinhthuan.example205.service.impl;

import com.phamdinhthuan.example205.dto.ReviewDTO;
import com.phamdinhthuan.example205.mapper.ReviewMapper;
import com.phamdinhthuan.example205.repository.ReviewRepository;
import com.phamdinhthuan.example205.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    public List<ReviewDTO> getReviewsByProductId(Integer productId) {
        return reviewRepository.findByProductId(productId)
                .stream()
                .map(ReviewMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Double getAverageRating(Integer productId) {
        return reviewRepository.findAverageRatingByProductId(productId);
    }

    @Override
    public Long getTotalReviews(Integer productId) {
        return reviewRepository.countReviewsByProductId(productId);
    }
}