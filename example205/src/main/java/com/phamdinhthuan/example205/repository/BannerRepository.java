package com.phamdinhthuan.example205.repository;

 import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.phamdinhthuan.example205.Entity.Banner;

 

@Repository
public interface BannerRepository extends JpaRepository<Banner, Long> {
    List<Banner> findAllByOrderByPositionAsc();
    Optional<Banner> findByPosition(Integer position);
 
}
