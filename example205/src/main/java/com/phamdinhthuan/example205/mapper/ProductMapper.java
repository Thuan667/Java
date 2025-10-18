package com.phamdinhthuan.example205.mapper;

import org.springframework.stereotype.Component;

import com.phamdinhthuan.example205.Entity.Product;
// import com.phamdinhthuan.example205.Entity.Review;
import com.phamdinhthuan.example205.dto.ProductDTO;

// import java.util.List;
// import java.util.stream.Collectors;

@Component
public class ProductMapper {

    public ProductDTO toDTO(Product product) {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setId(product.getId());
        productDTO.setSize(product.getSize());
        productDTO.setColor(product.getColor());
        productDTO.setQuantity(product.getQuantity());
        productDTO.setUserId(product.getUserId());
        productDTO.setCategoryId(product.getCategoryId());
        productDTO.setDealId(product.getDealId());
        productDTO.setPhoto(product.getPhoto());
        productDTO.setBrand(product.getBrand());
        productDTO.setName(product.getName());
        productDTO.setDescription(product.getDescription());
        productDTO.setDetails(product.getDetails());
        productDTO.setPrice(product.getPrice());
        productDTO.setCreatedAt(product.getCreatedAt());
        productDTO.setUpdatedAt(product.getUpdatedAt());
        productDTO.setPhotoList(product.getPhotoList());

        if (product.getCategory() != null) {
            productDTO.setCategoryName(product.getCategory().getName());
        }
        // Assuming you calculate average rating and review count separately
        // productDTO.setAverageRating(calculateAverageRating(product.getReviews()));
        // productDTO.setNumReviews((long) product.getReviews().size());

        return productDTO;
    }

    // private Double calculateAverageRating(List<Review> reviews) {
    // if (reviews.isEmpty()) return 0.0;
    // return reviews.stream().mapToDouble(Review::getRating).average().orElse(0.0);
    // }
}
