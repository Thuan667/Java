package com.phamdinhthuan.example205.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
 import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phamdinhthuan.example205.dto.ProductDTO;
import com.phamdinhthuan.example205.service.ProductService;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // Lấy tất cả sản phẩm
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        List<ProductDTO> productDTOs = productService.getAllProducts();
        return ResponseEntity.ok(productDTOs);
    }

    // Lấy sản phẩm theo ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Integer id) {
        ProductDTO productDTO = productService.getProductById(id);
        if (productDTO != null) {
            return ResponseEntity.ok(productDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/categories/{categoryId}/products")
    public ResponseEntity<Map<String, Object>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {
        Page<ProductDTO> productPage = productService.getProductsByCategory(categoryId, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put("products", productPage.getContent());
        response.put("currentPage", productPage.getNumber());
        response.put("totalItems", productPage.getTotalElements());
        response.put("totalPages", productPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

 

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDTO> createProduct(
            @RequestPart("product") String productJson,
            @RequestPart("photos") MultipartFile[] photos) {

        // Chuyển chuỗi JSON thành đối tượng ProductDTO
        ObjectMapper objectMapper = new ObjectMapper();
        ProductDTO productDTO;
        try {
            productDTO = objectMapper.readValue(productJson, ProductDTO.class); // Chuyển chuỗi JSON thành DTO
        } catch (JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // Lỗi nếu không thể chuyển đổi JSON
        }

        // Lưu ảnh và lấy tên file
        List<String> fileNames = new ArrayList<>();
        for (MultipartFile file : photos) {
            if (!file.isEmpty()) {
                try {
                    String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                    Path path = Paths.get("D:\\Web2\\frontend\\public\\img\\" + fileName);
                    Files.createDirectories(path.getParent());
                    Files.write(path, file.getBytes());
                    fileNames.add(fileName);
                } catch (IOException e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
            }
        }

        // Gán danh sách tên ảnh vào DTO
        productDTO.setPhotoList(fileNames);

        // Tạo sản phẩm mới
        ProductDTO createdProduct = productService.createProduct(productDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    @PutMapping(value = "/{productId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable("productId") Integer productId, // ID sản phẩm cần sửa
            @RequestPart("product") String productJson, // Dữ liệu sản phẩm
            @RequestPart(value = "photos", required = false) MultipartFile[] photos) { // Ảnh có thể thay đổi hoặc không

        // Chuyển chuỗi JSON thành đối tượng ProductDTO
        ObjectMapper objectMapper = new ObjectMapper();
        ProductDTO productDTO;
        try {
            productDTO = objectMapper.readValue(productJson, ProductDTO.class); // Chuyển chuỗi JSON thành DTO
        } catch (JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // Lỗi nếu không thể chuyển đổi JSON
        }

        // Kiểm tra nếu sản phẩm có tồn tại trong hệ thống
        ProductDTO existingProduct = productService.getProductById(productId);
        if (existingProduct == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // Nếu không tìm thấy sản phẩm
        }

        // Cập nhật thông tin sản phẩm từ productDTO
        existingProduct.setName(productDTO.getName());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setPrice(productDTO.getPrice());
        // Cập nhật các trường khác nếu có

        // Nếu có ảnh mới, lưu và cập nhật tên ảnh
        if (photos != null && photos.length > 0) {
            List<String> fileNames = new ArrayList<>();

            // Xóa ảnh cũ nếu có
            if (existingProduct.getPhotoList() != null) {
                // Nếu danh sách ảnh cũ có sẵn, chuyển sang một ArrayList mới để có thể thay đổi
                List<String> currentPhotos = new ArrayList<>(existingProduct.getPhotoList());

                // Xóa ảnh cũ (hoặc giữ lại nếu muốn)
                currentPhotos.clear(); // Xóa tất cả ảnh cũ trước khi thêm ảnh mới

                // Cập nhật ảnh mới
                for (MultipartFile file : photos) {
                    if (!file.isEmpty()) {
                        try {
                            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                            Path path = Paths.get("D:\\Web2\\frontend\\public\\img\\" + fileName);
                            Files.createDirectories(path.getParent());
                            Files.write(path, file.getBytes());
                            fileNames.add(fileName); // Thêm ảnh mới vào danh sách
                        } catch (IOException e) {
                            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // Lỗi khi lưu ảnh
                                                                                                    // mới
                        }
                    }
                }

                // Cập nhật danh sách ảnh mới vào sản phẩm
                existingProduct.setPhotoList(fileNames);
            }
        }

        // Cập nhật sản phẩm trong cơ sở dữ liệu
        ProductDTO updatedProduct = productService.updateProduct(productId, existingProduct);

        // Trả về sản phẩm đã được cập nhật
        return ResponseEntity.status(HttpStatus.OK).body(updatedProduct);
    }

    // Xóa sản phẩm
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {

        boolean isDeleted = productService.deleteProduct(id);
        if (isDeleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Tìm sản phẩm theo tên
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProductsByName(@RequestParam("name") String name) {
        List<ProductDTO> productDTOs = productService.searchProductsByName(name);
        if (productDTOs.isEmpty()) {
            return ResponseEntity.noContent().build(); // Trả về mã lỗi 204 nếu không tìm thấy sản phẩm
        }
        return ResponseEntity.ok(productDTOs); // Trả về danh sách sản phẩm tìm được
    }
    
    @GetMapping("/export")
    public ResponseEntity<String> exportProductsToExcel() {
        try {
            // Lấy thư mục Downloads từ hệ thống
            String userHome = System.getProperty("user.home");
            if (userHome == null || userHome.isEmpty()) {
                return ResponseEntity.internalServerError().body("Lỗi: Không thể lấy thư mục người dùng (user.home)!");
            }
    
            // Định nghĩa đường dẫn tệp Excel lưu vào thư mục Downloads
            Path downloadPath = Paths.get(userHome, "Downloads", "products.xlsx");
    
            // Kiểm tra xem thư mục Downloads đã tồn tại chưa, nếu chưa thì tạo mới
            File downloadDir = new File(userHome, "Downloads");
            if (!downloadDir.exists()) {
                boolean created = downloadDir.mkdirs();
                if (!created) {
                    return ResponseEntity.internalServerError().body("Lỗi: Không thể tạo thư mục Downloads!");
                }
            }
    
            // Lấy dữ liệu sản phẩm từ cơ sở dữ liệu và xuất sang Excel
            ByteArrayInputStream in = productService.exportProductsToExcel();
            
            // Lưu tệp Excel vào thư mục Downloads
            Files.copy(in, downloadPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    
            return ResponseEntity.ok("File đã lưu thành công vào: " + downloadPath.toString());
    
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Lỗi khi lưu file: " + e.getMessage());
        }
    }
    

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File rỗng! Vui lòng chọn một file Excel hợp lệ.");
        }
    
        try {
            productService.saveProductsFromExcel(file);  // Lưu sản phẩm từ file Excel vào database
            return ResponseEntity.ok("Upload file thành công và lưu sản phẩm vào database!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi khi xử lý file: " + e.getMessage());
        }
    }
    

}
