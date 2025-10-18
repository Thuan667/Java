package com.phamdinhthuan.example205.dto;

import com.phamdinhthuan.example205.Entity.Product;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ProductDTO {

    private Integer id;
    private String size;
    private String color;
    private Integer quantity;
    private Integer userId;
    private Integer categoryId;
    private Integer dealId;
    private String photo;
    private String brand;
    private String name;
    private String description;
    private String details;
    private Double price;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // private Double averageRating;
    // private Long numReviews;
    private String categoryName;

    private List<String> photoList;

    public ProductDTO() {
        // Mặc định không làm gì cả
    }

    // Constructor sử dụng Product để tạo ProductDTO
    public ProductDTO(Product product) {
        this.id = product.getId();
        this.size = product.getSize();
        this.color = product.getColor();
        this.quantity = product.getQuantity();
        this.userId = product.getUserId();
        this.categoryId = product.getCategoryId();
        this.dealId = product.getDealId();
        this.photo = product.getPhoto();
        this.brand = product.getBrand();
        this.name = product.getName();
        this.description = product.getDescription();
        this.details = product.getDetails();
        this.price = product.getPrice();
        this.createdAt = product.getCreatedAt();
        this.updatedAt = product.getUpdatedAt();
        this.photoList = product.getPhotoList();

        if (product.getCategory() != null) {
            this.categoryName = product.getCategory().getName();
        }
    }

    // ===== GETTERS & SETTERS =====

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getDealId() {
        return dealId;
    }

    public void setDealId(Integer dealId) {
        this.dealId = dealId;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // public Double getAverageRating() { return averageRating; }
    // public void setAverageRating(Double averageRating) { this.averageRating =
    // averageRating; }

    // public Long getNumReviews() { return numReviews; }
    // public void setNumReviews(Long numReviews) { this.numReviews = numReviews; }

    public List<String> getPhotoList() {
        return photoList;
    }

    public void setPhotoList(List<String> photoList) {
        this.photoList = photoList;
    }

    // Phương thức static để chuyển từ List<Product> sang List<ProductDTO>
    public static List<ProductDTO> fromProductList(List<Product> products) {
        return products.stream()
                .map(ProductDTO::new)
                .collect(Collectors.toList());
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

}
