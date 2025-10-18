package com.phamdinhthuan.example205.repository;

import com.phamdinhthuan.example205.Entity.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotoRepository extends JpaRepository<Photo, Long> {
    // Bạn có thể thêm các phương thức tùy chỉnh ở đây nếu cần
}