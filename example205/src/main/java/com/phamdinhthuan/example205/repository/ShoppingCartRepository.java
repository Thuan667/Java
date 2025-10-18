package com.phamdinhthuan.example205.repository;

import com.phamdinhthuan.example205.Entity.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Integer> {

    // Tìm giỏ hàng của người dùng
    List<ShoppingCart> findByUserId(Integer userId);

    // Tìm giỏ hàng theo stockId
    ShoppingCart findByUserIdAndStockId(Integer userId, Integer stockId);
}
