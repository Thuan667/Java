package com.phamdinhthuan.example205.service;

import com.phamdinhthuan.example205.dto.CategoryDTO;
import com.phamdinhthuan.example205.Entity.Product;

import java.util.List;

public interface CategoryService {
    
    List<CategoryDTO> getAll();
    
    CategoryDTO getById(Integer id);
    
    CategoryDTO create(CategoryDTO dto);
    
    CategoryDTO update(Integer id, CategoryDTO dto);
    
    void delete(Integer id);
    
    List<Product> getTopSelling(Integer categoryId);
    
    List<Product> getNewest(Integer categoryId, boolean paginated);
}
