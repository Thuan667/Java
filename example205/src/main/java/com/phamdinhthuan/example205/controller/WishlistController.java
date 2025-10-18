package com.phamdinhthuan.example205.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.phamdinhthuan.example205.dto.WishlistDTO;
import com.phamdinhthuan.example205.security.jwt.JwtUtils;
import com.phamdinhthuan.example205.service.WishlistService;

@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
@RestController
@RequestMapping("api/product/wishlist")
public class WishlistController {

    private final JwtUtils jwtUtils;

    @Autowired
    private WishlistService wishlistService;

    public WishlistController(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @GetMapping
    public ResponseEntity<?> getWishlist(@RequestHeader("Authorization") String token,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "5") int size) {
        try {
            Integer userId = getUserIdFromToken(token);
            Page<WishlistDTO> wishlist = wishlistService.getWishlistForUser(userId, page, size);
            return ResponseEntity.ok(wishlist);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Lỗi lấy danh sách yêu thích: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> addProductToWishlist(
        @RequestHeader("Authorization") String token,
        @RequestBody WishlistDTO wishlistDTO
    ) {
        try {
            Integer userId = getUserIdFromToken(token);
            wishlistService.addProductToWishlist(userId, wishlistDTO.getProductId());
            return ResponseEntity.ok("Đã thêm vào wishlist!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi thêm wishlist: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeProductFromWishlist(
        @RequestHeader("Authorization") String token,
        @PathVariable Integer id
    ) {
        try {
            Integer userId = getUserIdFromToken(token);
            wishlistService.removeProductFromWishlist(userId, id);
            return ResponseEntity.ok("Đã xóa khỏi wishlist!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi xóa wishlist: " + e.getMessage());
        }
    }

    @GetMapping("/count")
    public Long countWishlist(@RequestHeader("Authorization") String token) {
        Integer userId = getUserIdFromToken(token);
        return wishlistService.countWishlist(userId);
    }

    private Integer getUserIdFromToken(String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            return jwtUtils.getUserIdFromJwtToken(token);
        } catch (Exception e) {
            throw new RuntimeException("Token không hợp lệ: " + e.getMessage());
        }
    }
}
