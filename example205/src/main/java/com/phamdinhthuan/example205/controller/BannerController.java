package com.phamdinhthuan.example205.controller;

 
 import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.phamdinhthuan.example205.Entity.Banner;
import com.phamdinhthuan.example205.repository.BannerRepository;
 
@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
@RestController
@RequestMapping("/api/banners")
public class BannerController {

  
    @Autowired
    private BannerRepository bannerRepository;

    // Lấy danh sách banner
@PutMapping("/{position}")
public ResponseEntity<?> updateBanner(
        @PathVariable Integer position,
        @RequestParam(value = "file", required = false) MultipartFile file,
        @RequestParam("title") String title,
        @RequestParam(value = "status") boolean status,
        @RequestParam(value = "newPosition", required = false) String newPositionStr) {

    // Lấy banner hiện tại
    Optional<Banner> optionalBanner = bannerRepository.findByPosition(position);
    if (optionalBanner.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Banner không tồn tại");
    }

    Banner banner = optionalBanner.get();

    // Parse newPosition nếu có, nếu không thì dùng lại position hiện tại
    Integer newPosition;
    try {
        newPosition = (newPositionStr == null || newPositionStr.isBlank())
            ? banner.getPosition()
            : Integer.parseInt(newPositionStr);
    } catch (NumberFormatException e) {
        return ResponseEntity.badRequest().body("newPosition không hợp lệ");
    }

    // Kiểm tra trùng vị trí
    if (!newPosition.equals(position)) {
        Optional<Banner> existingBanner = bannerRepository.findByPosition(newPosition);
        if (existingBanner.isPresent()) {
            return ResponseEntity.badRequest().body("Vị trí mới đã tồn tại");
        }
    }

    // Cập nhật ảnh nếu có
    if (file != null && !file.isEmpty()) {
        try {
            if (banner.getImage() != null) {
                Path oldPath = Paths.get("D:\\Web2\\frontend\\public\\img\\" + banner.getImage());
                Files.deleteIfExists(oldPath);
            }
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path newPath = Paths.get("D:\\Web2\\frontend\\public\\img\\" + fileName);
            Files.write(newPath, file.getBytes());
            banner.setImage(fileName);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi khi xử lý ảnh");
        }
    }

    // Cập nhật dữ liệu còn lại
    banner.setTitle(title);
    banner.setStatus(status);
    banner.setPosition(newPosition);
    bannerRepository.save(banner);

    return ResponseEntity.ok("Cập nhật banner thành công");
}

    @GetMapping
    public ResponseEntity<List<Banner>> getAllBanners() {
        List<Banner> banners = bannerRepository.findAllByOrderByPositionAsc();
        return ResponseEntity.ok(banners);
    }
 
    @GetMapping("/{position}")
    public ResponseEntity<?> getBannerByPosition(@PathVariable Integer position) {
        Optional<Banner> optionalBanner = bannerRepository.findByPosition(position);
        if (optionalBanner.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Banner không tồn tại với vị trí " + position);
        }
        return ResponseEntity.ok(optionalBanner.get());
    }

@PostMapping
public ResponseEntity<?> createBanner(
        @RequestParam("title") String title,
        @RequestParam("status") boolean status,
        @RequestParam("position") Integer position,
        @RequestParam("file") MultipartFile file) {

    // Kiểm tra đã có banner cùng vị trí chưa
    Optional<Banner> existingBanner = bannerRepository.findByPosition(position);
    if (existingBanner.isPresent()) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT) // Trả về mã lỗi 409 nếu trùng vị trí
            .body("Đã tồn tại banner ở vị trí " + position);
    }

    // Lưu ảnh lên ổ
    String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
    Path uploadPath = Paths.get("D:\\Web2\\frontend\\public\\img\\" + fileName);
    try {
        Files.createDirectories(uploadPath.getParent());
        Files.write(uploadPath, file.getBytes());
    } catch (IOException e) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR) // Trả về mã lỗi 500 nếu có lỗi khi lưu ảnh
            .body("Lỗi khi lưu ảnh mới");
    }

    // Tạo đối tượng Banner và lưu vào DB
    Banner banner = new Banner();
    banner.setTitle(title);
    banner.setStatus(status);
    banner.setPosition(position);
    banner.setImage(fileName);
    bannerRepository.save(banner);

    return ResponseEntity
        .status(HttpStatus.CREATED) // Trả về mã thành công 201
        .body("Tạo mới banner thành công");
}
@DeleteMapping("/{position}")
public ResponseEntity<?> deleteBanner(@PathVariable Integer position) {
    Optional<Banner> optionalBanner = bannerRepository.findByPosition(position);
    if (optionalBanner.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Banner không tồn tại");
    }

    Banner banner = optionalBanner.get();

    // Xóa ảnh nếu có
    if (banner.getImage() != null) {
        Path imagePath = Paths.get("D:\\Web2\\frontend\\public\\img\\" + banner.getImage());
        try {
            Files.deleteIfExists(imagePath);  // Xóa ảnh
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi khi xóa ảnh");
        }
    }

    // Xóa banner khỏi cơ sở dữ liệu
    bannerRepository.delete(banner);
    return ResponseEntity.ok("Xóa banner thành công");
}

}
