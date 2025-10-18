package com.phamdinhthuan.example205.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.phamdinhthuan.example205.Entity.Stock;

import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Integer> {
    
    List<Stock> findByProductId(Integer productId);

    boolean existsByProductIdAndQuantityGreaterThan(Integer productId, int quantity);
}
