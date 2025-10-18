package com.phamdinhthuan.example205.controller;

import com.phamdinhthuan.example205.dto.CategoryDTO;
import com.phamdinhthuan.example205.dto.ProductDTO;
import com.phamdinhthuan.example205.service.CategoryService;
import com.phamdinhthuan.example205.service.ProductService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)

@RestController
@RequestMapping("/api/product/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ProductService productService;

    // Get all categories
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.getAll();
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    // Get category by id
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Integer id) {
        try {
            CategoryDTO category = categoryService.getById(id);
            return new ResponseEntity<>(category, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Get top-selling products in a category
    @GetMapping("/{id}/top-selling")
    public ResponseEntity<List<ProductDTO>> getTopSellingProducts(@PathVariable Integer id) {
        List<ProductDTO> products = categoryService.getTopSelling(id).stream()
                .map(product -> new ProductDTO(product)) // Convert to ProductDTO if necessary
                .toList();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // Get new products in a category
    @GetMapping("/{id}/new")
    public ResponseEntity<Page<ProductDTO>> getNewProductsByCategory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size) {

        Page<ProductDTO> products = productService.getNewestProductsByCategory(id, page, size);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // Lấy tất cả sản phẩm theo category id
    @GetMapping("/{id}/products")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Integer id) {
        List<ProductDTO> products = productService.getProductsByCategoryId(id);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // Create a new category
    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody CategoryDTO categoryDTO) {
        CategoryDTO createdCategory = categoryService.create(categoryDTO);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    // Update an existing category
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(@PathVariable Integer id, @RequestBody CategoryDTO categoryDTO) {
        try {
            CategoryDTO updatedCategory = categoryService.update(id, categoryDTO);
            return new ResponseEntity<>(updatedCategory, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Delete a category
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Integer id) {
        try {
            categoryService.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
