package com.phamdinhthuan.example205.controller;

import com.phamdinhthuan.example205.dto.ShoppingCartDTO;
import com.phamdinhthuan.example205.security.jwt.JwtUtils;
import com.phamdinhthuan.example205.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
@RestController
@RequestMapping("api/product/cart-list")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private JwtUtils jwtUtils;

    // Lấy tất cả sản phẩm trong giỏ hàng của người dùng
    @GetMapping
    public List<ShoppingCartDTO> getAll(@RequestHeader("Authorization") String token) {
        Integer userId = getUserIdFromToken(token); // Lấy userId từ token
        return shoppingCartService.getAllByUserId(userId);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ShoppingCartDTO>> getCartListByUser(@PathVariable Integer userId) {
        List<ShoppingCartDTO> cartList = shoppingCartService.getCartListByUser(userId);
        return ResponseEntity.ok(cartList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShoppingCartDTO> getCartById(@PathVariable Integer id) {
        ShoppingCartDTO response = shoppingCartService.getCartWithProduct(id);
        return ResponseEntity.ok(response);
    }

    // Thêm sản phẩm vào giỏ hàng
    @PostMapping
    public ShoppingCartDTO addItem(@RequestHeader("Authorization") String token,
            @RequestBody ShoppingCartDTO shoppingCartDTO) {
        Integer userId = getUserIdFromToken(token); // Lấy userId từ token
        shoppingCartDTO.setUserId(userId); // Đảm bảo rằng shoppingCartDTO chứa userId

        System.out.println("Received shopping cart DTO: " + shoppingCartDTO); // Log để kiểm tra

        return shoppingCartService.addItemToCart(shoppingCartDTO);
    }

    // Cập nhật sản phẩm trong giỏ hàng
    @PutMapping("/{id}")
    public void updateItem(@PathVariable Integer id, @RequestBody ShoppingCartDTO shoppingCartDTO) {
        shoppingCartService.updateCartItem(id, shoppingCartDTO);
    }

    // Xóa sản phẩm khỏi giỏ hàng
    @DeleteMapping("/{id}")
    public void deleteItem(@PathVariable Integer id) {
        shoppingCartService.deleteCartItem(id);
    }

    // Lấy số lượng sản phẩm trong giỏ hàng
    @GetMapping("/count")
    public Integer getCartCount(@RequestHeader("Authorization") String token) {
        Integer userId = getUserIdFromToken(token); // Lấy userId từ token
        return shoppingCartService.getCartCount(userId);
    }

    // Lấy tổng giá trị của giỏ hàng
    @GetMapping("/total")
    public double getCartTotal(@RequestHeader("Authorization") String token) {
        Integer userId = getUserIdFromToken(token); // Lấy userId từ token
        return shoppingCartService.getTotalPrice(userId);
    }

    // Giải mã userId từ token
    private Integer getUserIdFromToken(String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            return jwtUtils.getUserIdFromJwtToken(token); // Sử dụng JwtUtils để lấy userId từ token
        } catch (Exception e) {
            throw new RuntimeException("Token không hợp lệ: " + e.getMessage());
        }
    }
}
