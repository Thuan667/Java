package com.phamdinhthuan.example205.mapper;

import com.phamdinhthuan.example205.dto.ShoppingCartDTO;



import com.phamdinhthuan.example205.Entity.ShoppingCart;

public class ShoppingCartMapper {

    public static ShoppingCartDTO toDTO(ShoppingCart shoppingCart) {
        ShoppingCartDTO dto = new ShoppingCartDTO();
        dto.setId(shoppingCart.getId());
        dto.setUserId(shoppingCart.getUserId());
        dto.setStockId(shoppingCart.getStockId());
        dto.setQuantity(shoppingCart.getQuantity());

        return dto;
    }

    public static ShoppingCart toEntity(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setId(shoppingCartDTO.getId());
        shoppingCart.setUserId(shoppingCartDTO.getUserId());
        shoppingCart.setStockId(shoppingCartDTO.getStockId());
        shoppingCart.setQuantity(shoppingCartDTO.getQuantity());

        return shoppingCart;
    }
}
