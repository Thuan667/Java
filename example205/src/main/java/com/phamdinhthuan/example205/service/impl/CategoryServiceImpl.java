package com.phamdinhthuan.example205.service.impl;


import com.phamdinhthuan.example205.Entity.Category;
import com.phamdinhthuan.example205.Entity.Product;
import com.phamdinhthuan.example205.dto.CategoryDTO;
import com.phamdinhthuan.example205.mapper.CategoryMapper;
import com.phamdinhthuan.example205.repository.CategoryRepository;
import com.phamdinhthuan.example205.repository.ProductRepository;
import com.phamdinhthuan.example205.service.CategoryService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ProductRepository productRepository;

    @Override
    public List<CategoryDTO> getAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDTO getById(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        return CategoryMapper.toDTO(category);
    }

    @Override
    public CategoryDTO create(CategoryDTO dto) {
        Category category = CategoryMapper.toEntity(dto);
        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public CategoryDTO update(Integer id, CategoryDTO dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        category.setName(dto.getName());
        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public void delete(Integer id) {
        if (!categoryRepository.existsById(id))
            throw new EntityNotFoundException("Category not found");
        categoryRepository.deleteById(id);
    }

    @Override
    public List<Product> getTopSelling(Integer categoryId) {
        List<Product> products = productRepository.findByCategoryId(categoryId);
        for (Product p : products) {
            int numOrders = p.getStocks() != null
                    ? p.getStocks().stream()
                        .mapToInt(stock -> stock.getOrders() != null ? stock.getOrders().size() : 0)
                        .sum()
                    : 0;
            p.setQuantity(numOrders); // dùng quantity tạm lưu số lượng bán
        }
        return products.stream()
                .sorted(Comparator.comparing(Product::getQuantity).reversed())
                .limit(6)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> getNewest(Integer categoryId, boolean paginated) {
        if (paginated) {
            return productRepository.findByCategoryIdOrderByIdDesc(categoryId, PageRequest.of(0, 4)).getContent();
        }
        return productRepository.findTop4ByCategoryIdOrderByIdDesc(categoryId);
    }
}
