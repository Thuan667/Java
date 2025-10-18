package com.phamdinhthuan.example205.service;

import com.phamdinhthuan.example205.dto.ProductDTO;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

public interface ProductService {
    List<ProductDTO> getAllProducts();

    ProductDTO getProductById(Integer id);

    ProductDTO createProduct(ProductDTO productDTO);

    ProductDTO updateProduct(Integer id, ProductDTO productDTO);

    boolean deleteProduct(Integer id);

    List<ProductDTO> getProductsByCategoryId(Integer categoryId);

    Page<ProductDTO> getNewestProductsByCategory(Long categoryId, int page, int size);

    Page<ProductDTO> getProductsByCategory(Long categoryId, int page, int size);

    List<ProductDTO> searchProductsByName(String name);

     // Phương thức để xuất sản phẩm ra file Excel
     void saveProductsFromExcel(MultipartFile file);
     // Phương thức để nhập sản phẩm từ file Excel
     ByteArrayInputStream exportProductsToExcel() throws IOException;
    }
