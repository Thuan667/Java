package com.phamdinhthuan.example205.repository;

import com.phamdinhthuan.example205.Entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Integer> {}
