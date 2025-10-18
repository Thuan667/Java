package com.phamdinhthuan.example205.service;

import com.phamdinhthuan.example205.dto.ShoppingCartDTO;
import java.util.List;

public interface ShoppingCartService {

    List<ShoppingCartDTO> getAllByUserId(Integer userId);

    ShoppingCartDTO addItemToCart(ShoppingCartDTO shoppingCartDTO);

    void updateCartItem(Integer id, ShoppingCartDTO shoppingCartDTO);

    void deleteCartItem(Integer id);

    Integer getCartCount(Integer userId);

    Double getTotalPrice(Integer userId);

    ShoppingCartDTO getCartWithProduct(Integer id);

    List<ShoppingCartDTO> getCartListByUser(Integer userId);
}
