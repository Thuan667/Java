package com.phamdinhthuan.example205.mapper;

import org.springframework.stereotype.Component;
import com.phamdinhthuan.example205.Entity.Wishlist;
import com.phamdinhthuan.example205.dto.WishlistDTO;

@Component
public class WishlistMapper {

    public WishlistDTO toDTO(Wishlist wishlist) {
        WishlistDTO dto = new WishlistDTO();
        dto.setId(wishlist.getId());
        dto.setUserId(wishlist.getUserId());
        dto.setProductId(wishlist.getProductId());
        dto.setProductName(wishlist.getProduct().getName());
        dto.setProductImage(wishlist.getProduct().getPhoto());
        
        // Lấy giá từ Product và gán vào WishlistDTO
        Double productPrice = wishlist.getProduct().getPrice();
        dto.setProductPrice(productPrice != null ? productPrice : 0.0);
        dto.setStockAvailable(
            wishlist.getProduct().getStocks().stream()
                .anyMatch(stock -> stock.getQuantity() > 0)
        );
        
        dto.setCreatedAt(wishlist.getCreatedAt());
        dto.setUpdatedAt(wishlist.getUpdatedAt());
        
        return dto;
    }

    public Wishlist toEntity(WishlistDTO dto) {
        Wishlist wishlist = new Wishlist();
        wishlist.setId(dto.getId());
        wishlist.setUserId(dto.getUserId());
        wishlist.setProductId(dto.getProductId());
        wishlist.setCreatedAt(dto.getCreatedAt());
        wishlist.setUpdatedAt(dto.getUpdatedAt());
        return wishlist;
    }
}
