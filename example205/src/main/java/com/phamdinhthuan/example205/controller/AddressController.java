package com.phamdinhthuan.example205.controller;

import com.phamdinhthuan.example205.Entity.Address;
import com.phamdinhthuan.example205.dto.AddressDTO;
import com.phamdinhthuan.example205.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    // Tạo mới địa chỉ
    @PostMapping("/create")
    public ResponseEntity<?> createAddress(@RequestBody AddressDTO addressDTO) {
        // Lấy userId từ JWT hoặc từ thông tin đăng nhập
        Integer userId = 1; // Đảm bảo lấy từ người dùng đang đăng nhập

        Address address = addressService.createAddress(addressDTO, userId);
        return ResponseEntity.status(201).body(address);
    }

    // Lấy tất cả địa chỉ của người dùng
    @GetMapping("/user-addresses")
    public ResponseEntity<?> getUserAddresses() {
        Integer userId = 1; // Đảm bảo lấy từ người dùng đang đăng nhập

        return ResponseEntity.ok(addressService.getUserAddresses(userId));
    }

    // Lấy địa chỉ mặc định của người dùng
    @GetMapping("/default")
    public ResponseEntity<?> getDefaultAddress() {
        Integer userId = 1; // Đảm bảo lấy từ người dùng đang đăng nhập

        Address defaultAddress = addressService.getDefaultAddress(userId);
        return ResponseEntity.ok(defaultAddress);
    }

    // Cập nhật địa chỉ
    @PutMapping("/update/{addressId}")
    public ResponseEntity<?> updateAddress(@PathVariable Integer addressId, @RequestBody AddressDTO addressDTO) {
        Address address = addressService.updateAddress(addressId, addressDTO);
        return ResponseEntity.ok(address);
    }

    // Xóa địa chỉ
    @DeleteMapping("/delete/{addressId}")
    public ResponseEntity<?> deleteAddress(@PathVariable Integer addressId) {
        addressService.deleteAddress(addressId);
        return ResponseEntity.ok().build();
    }
}
