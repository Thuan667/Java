package com.phamdinhthuan.example205.service;

 
import org.springframework.web.multipart.MultipartFile;

public interface BannerService {
    String updateBannerImage(Long id, MultipartFile[] photos);
}


    