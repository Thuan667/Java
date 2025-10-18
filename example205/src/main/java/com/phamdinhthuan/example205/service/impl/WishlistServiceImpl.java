package com.phamdinhthuan.example205.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.phamdinhthuan.example205.Entity.Product;
import com.phamdinhthuan.example205.Entity.Wishlist;
import com.phamdinhthuan.example205.dto.WishlistDTO;
 import com.phamdinhthuan.example205.repository.ProductRepository;
import com.phamdinhthuan.example205.repository.StockRepository;
import com.phamdinhthuan.example205.repository.WishlistRepository;
import com.phamdinhthuan.example205.service.WishlistService;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
 @Service
public class WishlistServiceImpl implements WishlistService {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockRepository stockRepository;

    public long countWishlist(Integer userId) {
        return wishlistRepository.countByUserId(userId);
    }
    

    // public List<WishlistDTO> getWishlistForUser(Integer userId) {
    //     List<Wishlist> wishlistItems = wishlistRepository.findByUserId(userId);
    
    //     return wishlistItems.stream()
    //             .map(wishlist -> {
    //                 Product product = wishlist.getProduct();
    //                 if (product == null) {
    //                     return null; // hoặc bỏ qua bằng cách dùng filter ở trên
    //                 }
    //                 boolean stockAvailable = stockRepository.existsByProductIdAndQuantityGreaterThan(product.getId(), 0);
    //                 return new WishlistDTO(
    //                         wishlist.getId(),
    //                         wishlist.getUserId(),
    //                         product.getId(),
    //                         product.getName(),
    //                         product.getPhoto(),
    //                         stockAvailable,
    //                         wishlist.getCreatedAt(),
    //                         wishlist.getUpdatedAt()
    //                 );
    //             })
    //             .filter(item -> item != null) // Bỏ qua những item lỗi
    //             .collect(Collectors.toList());
    // }

    // @Override
    // public WishlistDTO addProductToWishlist(Integer userId, Integer productId) {
    //     Wishlist existingWishlistItem = wishlistRepository.findByUserIdAndProductId(userId, productId).orElse(null);
    //     if (existingWishlistItem != null) {
    //         throw new IllegalStateException("Product already in wishlist");
    //     }

    //     Product product = productRepository.findById(productId)
    //             .orElseThrow(() -> new IllegalArgumentException("Product not found"));

    //     Wishlist newWishlistItem = new Wishlist();
    //     newWishlistItem.setUserId(userId);
    //     // newWishlistItem.setProduct(product); // Quan hệ @ManyToOne
    //     newWishlistItem.setProductId(productId); 
    //     newWishlistItem = wishlistRepository.save(newWishlistItem);

    //     boolean stockAvailable = stockRepository.existsByProductIdAndQuantityGreaterThan(productId, 0);

    //     return new WishlistDTO(
    //             newWishlistItem.getId(),
    //             newWishlistItem.getUserId(),
    //             product.getId(),
    //             product.getName(),
    //             product.getPhoto(),
    //             stockAvailable,
    //             newWishlistItem.getCreatedAt(),
    //             newWishlistItem.getUpdatedAt()
    //     );
    // }


@Override
@Transactional
public WishlistDTO addProductToWishlist(Integer userId, Integer productId) {
    // ✅ Kiểm tra đã tồn tại chưa
    Optional<Wishlist> existing = wishlistRepository.findByUserIdAndProductId(userId, productId);
    if (existing.isPresent()) {
        throw new IllegalStateException("Sản phẩm đã có trong wishlist");
    }

    // ✅ Tìm sản phẩm
    Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));

    // ✅ Tạo mới wishlist item
    Wishlist wishlist = new Wishlist();
    wishlist.setUserId(userId);
    wishlist.setProductId(productId);
    wishlist.setProduct(product); // sử dụng quan hệ @ManyToOne
    wishlist.setCreatedAt(LocalDateTime.now());
    wishlist.setUpdatedAt(LocalDateTime.now());
    Wishlist savedWishlist = wishlistRepository.save(wishlist);

    // ✅ Kiểm tra còn hàng hay không
    boolean hasStock = stockRepository.existsByProductIdAndQuantityGreaterThan(productId, 0);

    // ✅ Trả về DTO
    WishlistDTO dto = new WishlistDTO();
    dto.setId(savedWishlist.getId());
    dto.setUserId(userId);
    dto.setProductId(product.getId());
    dto.setProductName(product.getName());
    dto.setProductImage(product.getPhoto());
    dto.setProductPrice(product.getPrice());  
    dto.setStockAvailable(hasStock);
    dto.setCreatedAt(savedWishlist.getCreatedAt());
    dto.setUpdatedAt(savedWishlist.getUpdatedAt());

    return dto;
}

    @Override
    public void removeProductFromWishlist(Integer userId, Integer wishlistId) {
        Wishlist wishlistItem = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new IllegalArgumentException("Wishlist item not found"));

        if (!wishlistItem.getUserId().equals(userId)) {
            throw new IllegalStateException("You can only remove your own wishlist items");
        }

        wishlistRepository.delete(wishlistItem);
    }

    // @Override
    // public long countWishlistItems(Integer userId) {
    //     return wishlistRepository.countByUserId(userId);
    // }

    // public Page<WishlistDTO> getWishlistForUser(Integer userId, Pageable pageable) {
    //     Page<Wishlist> wishlistPage = wishlistRepository.findByUserId(userId, pageable);
    
    //     return wishlistPage.map(wishlist -> {
    //         Product product = wishlist.getProduct(); // eager hoặc fetch join
    //         WishlistDTO dto = new WishlistDTO();
    //         dto.setId(wishlist.getId());
    //         dto.setProductId(product.getId());
    //         dto.setProductName(product.getName());
    
    //         // ✅ Kiểm tra tồn kho
    //         boolean hasStock = product.getStocks().stream()
    //                 .anyMatch(stock -> stock.getQuantity() > 0);
    //         dto.setStockAvailable(hasStock);
    
    //         return dto;
    //     });
    // }
    


    // public List<WishlistDTO> getWishlistForUser(Integer userId) {
    //     List<Wishlist> wishlistList = wishlistRepository.findByUserId(userId);
    
    //     return wishlistList.stream().map(wishlist -> {
    //         Product product = wishlist.getProduct(); // eager load hoặc fetch join
    //         WishlistDTO dto = new WishlistDTO();
    //         dto.setId(wishlist.getId());
    //         dto.setProductId(product.getId());
    //         dto.setProductName(product.getName());
    
    //         // ✅ Kiểm tra tồn kho
    //         boolean hasStock = product.getStocks().stream()
    //                 .anyMatch(stock -> stock.getQuantity() > 0);
    //         dto.setStockAvailable(hasStock);
    
    //         return dto;
    //     }).collect(Collectors.toList());
    // }
    

    @Override
    public Page<WishlistDTO> getWishlistForUser(Integer userId, int page, int size) {
        // Lấy danh sách yêu thích của người dùng với phân trang
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("id")));
        Page<Wishlist> wishlistPage = wishlistRepository.findByUserId(userId, pageable);

        List<WishlistDTO> wishlistDTOs = new ArrayList<>();

        for (Wishlist item : wishlistPage.getContent()) {
            // Chuyển đổi từ Wishlist sang WishlistDTO
            WishlistDTO wishlistDTO = new WishlistDTO();
            wishlistDTO.setId(item.getId());
            wishlistDTO.setUserId(item.getUserId());
            wishlistDTO.setProductId(item.getProduct().getId());
            wishlistDTO.setProductName(item.getProduct().getName());
            wishlistDTO.setProductImage(item.getProduct().getPhoto()); // Optional, nếu có ảnh sản phẩm
            wishlistDTO.setProductPrice(item.getProduct().getPrice()); 
            wishlistDTO.setCreatedAt(item.getCreatedAt());
            wishlistDTO.setUpdatedAt(item.getUpdatedAt());

            // Kiểm tra tình trạng hàng tồn kho
            boolean isAvailable = item.getProduct().getStocks().stream()
                    .anyMatch(stock -> stock.getQuantity() > 0);
            wishlistDTO.setStockAvailable(isAvailable);

            // Thêm vào danh sách DTO
            wishlistDTOs.add(wishlistDTO);
        }

        // Chuyển đổi từ List thành Page để giữ phân trang
        return new PageImpl<>(wishlistDTOs, pageable, wishlistPage.getTotalElements());
    }
}
