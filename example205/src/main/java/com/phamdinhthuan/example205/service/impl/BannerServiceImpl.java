package com.phamdinhthuan.example205.service.impl;

import com.phamdinhthuan.example205.Entity.Banner;
import com.phamdinhthuan.example205.repository.BannerRepository;
import com.phamdinhthuan.example205.service.BannerService;

 
  import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerRepository bannerRepository;

    @Override
    public String updateBannerImage(Long id, MultipartFile[] photos) {
        // Kiểm tra banner đã tồn tại trong cơ sở dữ liệu
        Banner existingBanner = bannerRepository.findById(id).orElse(null);
        if (existingBanner == null) {
            return "Banner không tồn tại";
        }

        if (photos != null && photos.length > 0) {
            List<String> fileNames = new ArrayList<>();

            // Nếu banner có ảnh cũ, bạn có thể xóa ảnh cũ nếu cần
            if (existingBanner.getImage() != null) {
                // Xóa ảnh cũ nếu cần
                Path oldImagePath = Paths.get("D:/Web2/frontend/public/img/" + existingBanner.getImage());
                try {
                    Files.deleteIfExists(oldImagePath); // Xóa ảnh cũ
                } catch (IOException e) {
                    return "Không thể xóa ảnh cũ";
                }
            }

            // Lưu ảnh mới
            for (MultipartFile file : photos) {
                if (!file.isEmpty()) {
                    try {
                        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                        Path path = Paths.get("D:/Web2/frontend/public/img/" + fileName);
                        Files.createDirectories(path.getParent());
                        Files.write(path, file.getBytes());
                        fileNames.add(fileName);
                    } catch (IOException e) {
                        return "Lỗi khi lưu ảnh";
                    }
                }
            }

            // Cập nhật thông tin banner với ảnh mới
            existingBanner.setImage(fileNames.get(0)); // Chỉ cập nhật một ảnh (hoặc bạn có thể cập nhật nhiều ảnh)
            bannerRepository.save(existingBanner);

            return "Banner đã được cập nhật";
        }

        return "Không có ảnh để cập nhật";
    }
}



