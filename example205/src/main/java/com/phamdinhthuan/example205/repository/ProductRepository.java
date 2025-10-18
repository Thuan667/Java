package com.phamdinhthuan.example205.repository;

import java.util.List;
// import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.phamdinhthuan.example205.Entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    // Tìm sản phẩm theo tên
    List<Product> findByName(String name);

    // Tìm sản phẩm theo categoryId
    List<Product> findByCategoryId(Integer categoryId);

    // Tìm sản phẩm theo dealId
    List<Product> findByDealId(Integer dealId);

    // Tìm sản phẩm theo id (Optional)
    // Optional<Product> findById(Integer id);

    // Top-selling products in a category (dựa vào tổng số lượng trong bảng orders)
    @Query("""
            SELECT p FROM Product p
            JOIN Stock s ON s.productId = p.id
            JOIN Order o ON o.stockId = s.id
            WHERE p.categoryId = :categoryId
            GROUP BY p.id
            ORDER BY SUM(o.quantity) DESC
            """)
    List<Product> findTopSellingByCategoryId(@Param("categoryId") Integer categoryId);

    // Newest products in a category (dựa vào created_at)
    List<Product> findTop8ByCategoryIdOrderByCreatedAtDesc(Integer categoryId);

    Page<Product> findByCategoryIdOrderByIdDesc(Integer categoryId, Pageable pageable);

    List<Product> findTop4ByCategoryIdOrderByIdDesc(Integer categoryId);

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Product> findByCategoryId(Integer categoryId, Pageable pageable);

    List<Product> findByNameContainingIgnoreCase(String name);
}
