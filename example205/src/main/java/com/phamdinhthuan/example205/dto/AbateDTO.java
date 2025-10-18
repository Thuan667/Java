package com.phamdinhthuan.example205.dto;

import java.math.BigDecimal;
import java.util.List;

public class AbateDTO {

    private Integer userId;
    private String name;
    private String phone;
    private String email;
    private List<ProductItem> products;
    private BigDecimal totalMoney;
    private String provinces;
    private String district;
    private String wards;
    private String address;
    private Integer abateStatus = 0; // Default status
    private String txnRef; // thêm dòng này
    // Getters and Setters

    public void setTxnRef(String txnRef) {
        this.txnRef = txnRef;
    }

    // Getters and Setters
    public String getTxnRef() {
        return txnRef;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getAbateStatus() {
        return abateStatus;
    }

    public void setAbateStatus(Integer abateStatus) {
        this.abateStatus = abateStatus;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<ProductItem> getProducts() {
        return products;
    }

    public void setProducts(List<ProductItem> products) {
        this.products = products;
    }

    public BigDecimal getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(BigDecimal totalMoney) {
        this.totalMoney = totalMoney;
    }

    public String getProvinces() {
        return provinces;
    }

    public void setProvinces(String provinces) {
        this.provinces = provinces;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getWards() {
        return wards;
    }

    public void setWards(String wards) {
        this.wards = wards;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // Inner class cho từng sản phẩm
    public static class ProductItem {
        private String name;
        private int quantity;
        private double price;
        private Long productId;
        private Long stockId;
        private String photo;

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Long getStockId() {
            return stockId;
        }

        public void setStockId(Long stockId) {
            this.stockId = stockId;
        }

        public String getPhoto() {
            return photo;
        }

        public void setPhoto(String photo) {
            this.photo = photo;
        }
    }
}
