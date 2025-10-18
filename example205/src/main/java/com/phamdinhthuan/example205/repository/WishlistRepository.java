package com.phamdinhthuan.example205.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.phamdinhthuan.example205.Entity.Wishlist;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Integer> {

    List<Wishlist> findByUserId(Integer userId);

    Wishlist findByIdAndUserId(Integer id, Integer userId);

    Long countByUserId(Integer userId);

    Optional<Wishlist> findByUserIdAndProductId(Integer userId, Integer productId);

    void deleteByProductId(Integer productId); // Thêm phương thức này để xóa bản ghi liên quan đến productId

    @EntityGraph(attributePaths = { "product" })
    Page<Wishlist> findByUserId(Integer userId, Pageable pageable);

}
