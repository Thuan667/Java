package com.phamdinhthuan.example205.service.impl;

import com.phamdinhthuan.example205.dto.ShoppingCartDTO;
import com.phamdinhthuan.example205.Entity.Product;
import com.phamdinhthuan.example205.Entity.ShoppingCart;
import com.phamdinhthuan.example205.mapper.ShoppingCartMapper;
import com.phamdinhthuan.example205.repository.ShoppingCartRepository;
import com.phamdinhthuan.example205.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Override
    public ShoppingCartDTO getCartWithProduct(Integer id) {
        ShoppingCart cart = shoppingCartRepository.findById(id).orElseThrow();

        Product product = cart.getStock().getProduct();

        ShoppingCartDTO dto = new ShoppingCartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUserId());
        dto.setStockId(cart.getStockId());
        dto.setQuantity(cart.getQuantity());
        dto.setProductName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setPhoto(product.getPhoto());

        return dto;
    }

    @Override
    public List<ShoppingCartDTO> getCartListByUser(Integer userId) {
        List<ShoppingCart> carts = shoppingCartRepository.findByUserId(userId);
        List<ShoppingCartDTO> cartDTOs = new ArrayList<>();

        for (ShoppingCart cart : carts) {
            Product product = cart.getStock().getProduct();

            ShoppingCartDTO dto = new ShoppingCartDTO();
            dto.setId(cart.getId());
            dto.setUserId(cart.getUserId());
            dto.setStockId(cart.getStockId());
            dto.setQuantity(cart.getQuantity());
            dto.setProductName(product.getName());
            dto.setPrice(product.getPrice());
            dto.setPhoto(product.getPhoto());

            cartDTOs.add(dto);
        }

        return cartDTOs;
    }

    @Override
    public List<ShoppingCartDTO> getAllByUserId(Integer userId) {
        List<ShoppingCart> shoppingCarts = shoppingCartRepository.findByUserId(userId);
        return shoppingCarts.stream()
                .map(ShoppingCartMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ShoppingCartDTO addItemToCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart existingItem = shoppingCartRepository
                .findByUserIdAndStockId(shoppingCartDTO.getUserId(), shoppingCartDTO.getStockId());

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + shoppingCartDTO.getQuantity());
            shoppingCartRepository.save(existingItem);
            return ShoppingCartMapper.toDTO(existingItem);
        }

        ShoppingCart newItem = ShoppingCartMapper.toEntity(shoppingCartDTO);
        newItem = shoppingCartRepository.save(newItem);
        return ShoppingCartMapper.toDTO(newItem);
    }

    @Override
    public void updateCartItem(Integer id, ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = shoppingCartRepository.findById(id).orElseThrow();
        shoppingCart.setQuantity(shoppingCartDTO.getQuantity());
        shoppingCartRepository.save(shoppingCart);
    }

    @Override
    public void deleteCartItem(Integer id) {
        shoppingCartRepository.deleteById(id);
    }

    @Override
    public Integer getCartCount(Integer userId) {
        return shoppingCartRepository.findByUserId(userId).size();
    }

    public Double getTotalPrice(Integer userId) {
        List<ShoppingCart> cartList = shoppingCartRepository.findByUserId(userId);
        return cartList.stream()
                .mapToDouble(item -> item.getQuantity() * item.getStock().getProduct().getPrice())
                .sum();
    }

}
