package com.phamdinhthuan.example205.repository;

import com.phamdinhthuan.example205.Entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByProductId(Integer productId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = ?1")
    Double findAverageRatingByProductId(Integer productId);

    @Query("SELECT COUNT(r.id) FROM Review r WHERE r.productId = ?1")
    Long countReviewsByProductId(Integer productId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId")
     Double getAverageRatingByProductId(@Param("productId") Integer productId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.product.id = :productId")
    Long getReviewCountByProductId(@Param("productId") Integer productId);
    
}