package com.phamdinhthuan.example205.service;

 
import org.springframework.data.domain.Page;

import com.phamdinhthuan.example205.dto.WishlistDTO;

public interface WishlistService {

    WishlistDTO addProductToWishlist(Integer userId, Integer productId);

    void removeProductFromWishlist(Integer userId, Integer wishlistId);

    long countWishlist(Integer userId);
    
    Page<WishlistDTO> getWishlistForUser(Integer userId, int page, int size);
    
    // List<WishlistDTO> getWishlistForUser(Integer userId);

}
