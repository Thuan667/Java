package com.phamdinhthuan.example205.dto;

// import java.sql.Timestamp;

public class ReviewDTO {
    private Integer id;
    private Integer productId;
    private String name;
    private String email;
    private String review;
    private Integer rating;
    // private Timestamp createdAt;
    // private Timestamp updatedAt;

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getReview() { return review; }
    public void setReview(String review) { this.review = review; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    // public Timestamp getCreatedAt() { return createdAt; }
    // public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    // public Timestamp getUpdatedAt() { return updatedAt; }
    // public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
