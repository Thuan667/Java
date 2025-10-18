package com.phamdinhthuan.example205.service.impl;

import com.phamdinhthuan.example205.Entity.Product;
import com.phamdinhthuan.example205.dto.ProductDTO;
import com.phamdinhthuan.example205.helper.ExcelHelper;
import com.phamdinhthuan.example205.mapper.ProductMapper;
import com.phamdinhthuan.example205.repository.CategoryRepository;
import com.phamdinhthuan.example205.repository.ProductRepository;
import com.phamdinhthuan.example205.repository.UserRepository;
import com.phamdinhthuan.example205.repository.WishlistRepository;
import com.phamdinhthuan.example205.service.ProductService;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
 import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
 import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
 import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final CategoryRepository categoryRepository;

    private final UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;


    @Autowired
    private ProductMapper productMapper;

  
    @Autowired
    private WishlistRepository wishlistRepository;

    ProductServiceImpl(UserRepository userRepository, CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDTO getProductById(Integer id) {
        Optional<Product> product = productRepository.findById(id);
        return product.map(productMapper::toDTO).orElse(null);
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setSize(productDTO.getSize());
        product.setColor(productDTO.getColor());
        product.setQuantity(productDTO.getQuantity());
        product.setUserId(productDTO.getUserId());
        product.setCategoryId(productDTO.getCategoryId());
        product.setDealId(productDTO.getDealId());
        product.setPhoto(productDTO.getPhotoList() != null ? String.join(",", productDTO.getPhotoList()) : "");
        product.setBrand(productDTO.getBrand());
        product.setDescription(productDTO.getDescription());
        product.setDetails(productDTO.getDetails());
        product.setPrice(productDTO.getPrice());
        product.setCreatedAt(productDTO.getCreatedAt());
        product.setUpdatedAt(productDTO.getUpdatedAt());

        Product savedProduct = productRepository.save(product);
        return productMapper.toDTO(savedProduct);
    }

    @Override
    public ProductDTO updateProduct(Integer id, ProductDTO productDTO) {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            product.setName(productDTO.getName());
            product.setSize(productDTO.getSize());
            product.setColor(productDTO.getColor());
            product.setQuantity(productDTO.getQuantity());
            product.setUserId(productDTO.getUserId());
            product.setCategoryId(productDTO.getCategoryId());
            product.setDealId(productDTO.getDealId());
            product.setPrice(productDTO.getPrice());
            product.setDescription(productDTO.getDescription());
            product.setDetails(productDTO.getDetails());
            product.setBrand(productDTO.getBrand());
            product.setPhoto(productDTO.getPhotoList() != null ? String.join(",", productDTO.getPhotoList()) : "");
            product.setUpdatedAt(productDTO.getUpdatedAt());

            Product updatedProduct = productRepository.save(product);
            return productMapper.toDTO(updatedProduct);
        }
        return null;
    }

    @Override
    public boolean deleteProduct(Integer id) {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();

            // Xóa các bản ghi trong wishlist tham chiếu đến sản phẩm
            wishlistRepository.deleteByProductId(id); // Giả sử bạn có một repository cho wishlist

            // Thực hiện xóa ảnh (nếu có)
            String imageFolder = "D:\\Web2\\frontend\\public\\img\\";
            List<String> photoList = product.getPhotoList();
            if (photoList != null) {
                for (String fileName : photoList) {
                    try {
                        Path imagePath = Paths.get(imageFolder + fileName);
                        Files.deleteIfExists(imagePath); // Xóa ảnh
                    } catch (IOException e) {
                        System.err.println("Lỗi khi xóa ảnh: " + fileName);
                        e.printStackTrace();
                    }
                }
            }

            // Cuối cùng xóa sản phẩm trong bảng products
            productRepository.delete(product);
            return true;
        }
        return false;
    }

    @Override
    public Page<ProductDTO> getNewestProductsByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);
        return productPage.map(product -> {
            // Double avgRating =
            // reviewRepository.getAverageRatingByProductId(product.getId());
            // Long numReviews =
            // reviewRepository.getReviewCountByProductId(product.getId());
            // product.setAverageRating(avgRating != null ? avgRating : 0.0);
            // product.setNumReviews(numReviews != null ? numReviews : 0L);
            return new ProductDTO(product);
        });
    }

    @Override
    public List<ProductDTO> getProductsByCategoryId(Integer categoryId) {
        List<Product> products = productRepository.findByCategoryId(categoryId);
        return products.stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ProductDTO> getProductsByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);

        List<ProductDTO> dtos = productPage.getContent()
                .stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, productPage.getTotalElements());
    }

    @Override
    public List<ProductDTO> searchProductsByName(String name) {
        List<Product> products = productRepository.findByNameContainingIgnoreCase(name);
        return products.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setId(product.getId());
        productDTO.setName(product.getName());
        productDTO.setDescription(product.getDescription());
        productDTO.setPrice(product.getPrice());
        productDTO.setBrand(product.getBrand());

        // Kiểm tra và gán photoList từ Product entity (giả sử photoList là một danh
        // sách tên ảnh)
        if (product.getPhotoList() != null && !product.getPhotoList().isEmpty()) {
            // Chuyển danh sách tên ảnh thành chuỗi
            String photos = String.join(",", product.getPhotoList());
            productDTO.setPhoto(photos); // Gán vào DTO
        } else {
            productDTO.setPhoto(""); // Nếu không có ảnh, gán giá trị rỗng
        }

        return productDTO;
    }

    @Override
    public void saveProductsFromExcel(MultipartFile file) {
    try {
        if (!ExcelHelper.hasExcelFormat(file)) {
            throw new IllegalArgumentException("File không đúng định dạng Excel.");
        }

        List<ProductDTO> productDTOs = ExcelHelper.excelToProducts(file.getInputStream());
        List<Product> validProducts = new ArrayList<>();

        for (ProductDTO dto : productDTOs) {
            boolean isValid = true;

            // Kiểm tra category_id
            if (!categoryRepository.existsById(dto.getCategoryId())) {
                System.out.println("❌ Không tồn tại category_id: " + dto.getCategoryId());
                isValid = false;
            }

            // Kiểm tra user_id
            if (!userRepository.existsById(dto.getUserId())) {
                System.out.println("❌ Không tồn tại user_id: " + dto.getUserId());
                isValid = false;
            }

            // Nếu có deal_id thì kiểm tra (cho phép null)
       

            if (isValid) {
                Product product = new Product();
                product.setId(dto.getId());
                product.setName(dto.getName());
                product.setDescription(dto.getDescription());
                product.setPrice(dto.getPrice());
                product.setCategoryId(dto.getCategoryId());
                product.setQuantity(dto.getQuantity());
                product.setBrand(dto.getBrand());
                product.setSize(dto.getSize());
                product.setColor(dto.getColor());
                product.setUserId(dto.getUserId());
                 product.setPhoto(dto.getPhoto());
                product.setDetails(dto.getDetails());
                product.setCreatedAt(dto.getCreatedAt());
                product.setUpdatedAt(dto.getUpdatedAt());

                validProducts.add(product);
            }
        }

        if (!validProducts.isEmpty()) {
            productRepository.saveAll(validProducts);
        } else {
            System.out.println("⚠️ Không có sản phẩm nào hợp lệ để lưu.");
        }

    } catch (Exception e) {
        throw new RuntimeException("Không thể lưu sản phẩm từ file Excel: " + e.getMessage(), e);
    }
}

    
@Override
public ByteArrayInputStream exportProductsToExcel() throws IOException {
    // Lấy danh sách sản phẩm từ database
    List<Product> products = productRepository.findAll();
    
    // Chuyển đổi danh sách sản phẩm thành danh sách DTO
    List<ProductDTO> productDTOs = products.stream()
            .map(ProductDTO::new)
            .collect(Collectors.toList());

    // Khởi tạo đối tượng Workbook và ByteArrayOutputStream
    try (Workbook workbook = new XSSFWorkbook(); 
         ByteArrayOutputStream out = new ByteArrayOutputStream()) {

        // Tạo sheet và hàng tiêu đề
        Sheet sheet = workbook.createSheet("Products");
        Row headerRow = sheet.createRow(0);

        // Định nghĩa các cột
        String[] columns = {
            "ID", "Name", "Description", "Price", "Category", "Quantity", 
            "Brand", "Size", "Color", "User ID", "Category ID", 
            "Deal ID", "Photo", "Details", "Created At", "Updated At"
        };

        // Tạo các ô tiêu đề trong header row
        for (int i = 0; i < columns.length; i++) {
            headerRow.createCell(i).setCellValue(columns[i]);
        }

        // Duyệt qua danh sách sản phẩm DTO và thêm vào sheet
        int rowIdx = 1;
        for (ProductDTO dto : productDTOs) {
            Row row = sheet.createRow(rowIdx++);

            // Lấy các giá trị từ DTO và xử lý giá trị null
            row.createCell(0).setCellValue(dto.getId() != null ? dto.getId() : 0); // Nếu null, gán 0
            row.createCell(1).setCellValue(dto.getName() != null ? dto.getName() : ""); // Nếu null, gán chuỗi rỗng
            row.createCell(2).setCellValue(dto.getDescription() != null ? dto.getDescription() : ""); // Nếu null, gán chuỗi rỗng
            row.createCell(3).setCellValue(dto.getPrice() != null ? dto.getPrice() : 0); // Nếu null, gán 0
            row.createCell(4).setCellValue(dto.getCategoryName() != null ? dto.getCategoryName() : ""); // Nếu null, gán chuỗi rỗng
            row.createCell(5).setCellValue(dto.getQuantity() != null ? dto.getQuantity() : 0); // Nếu null, gán 0
            row.createCell(6).setCellValue(dto.getBrand() != null ? dto.getBrand() : ""); // Nếu null, gán chuỗi rỗng
            row.createCell(7).setCellValue(dto.getSize() != null ? dto.getSize() : ""); // Nếu null, gán chuỗi rỗng
            row.createCell(8).setCellValue(dto.getColor() != null ? dto.getColor() : ""); // Nếu null, gán chuỗi rỗng
            row.createCell(9).setCellValue(dto.getUserId() != null ? dto.getUserId() : 0); // Nếu null, gán 0
            row.createCell(10).setCellValue(dto.getCategoryId() != null ? dto.getCategoryId() : 0); // Nếu null, gán 0
            row.createCell(11).setCellValue(dto.getDealId() != null ? dto.getDealId() : 0); // Nếu null, gán 0
            row.createCell(12).setCellValue(dto.getPhoto() != null ? dto.getPhoto() : ""); // Nếu null, gán chuỗi rỗng
            row.createCell(13).setCellValue(dto.getDetails() != null ? dto.getDetails() : ""); // Nếu null, gán chuỗi rỗng

            // Xử lý ngày tháng (nếu null thì gán chuỗi rỗng)
            row.createCell(14).setCellValue(dto.getCreatedAt() != null ? dto.getCreatedAt().toString() : "");
            row.createCell(15).setCellValue(dto.getUpdatedAt() != null ? dto.getUpdatedAt().toString() : "");
        }

        // Ghi dữ liệu vào ByteArrayOutputStream
        workbook.write(out);
        
        // Trả về dữ liệu dưới dạng ByteArrayInputStream
        return new ByteArrayInputStream(out.toByteArray());
    } catch (Exception e) {
        throw new IOException("Lỗi khi xuất file Excel: " + e.getMessage(), e);
    }
}

}
