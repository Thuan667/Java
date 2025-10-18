package com.phamdinhthuan.example205.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phamdinhthuan.example205.Entity.Abate;
import com.phamdinhthuan.example205.dto.AbateDTO;
import com.phamdinhthuan.example205.dto.AbateDTO.ProductItem;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

public class AbateMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static Abate toEntity(AbateDTO dto) throws JsonProcessingException {
        Abate abate = new Abate();

        abate.setUserId(dto.getUserId()); // Nếu có
        abate.setName(dto.getName());
        abate.setPhone(dto.getPhone());
        abate.setEmail(dto.getEmail());
        abate.setTotalMoney(dto.getTotalMoney());

        List<ProductItem> products = dto.getProducts();
        if (products != null && !products.isEmpty()) {
            // Đảm bảo các trường price, productId, stockId được chuyển vào
            for (ProductItem product : products) {
                // Ví dụ bạn có thể chuyển đổi danh sách sản phẩm thành JSON string
                // Hoặc xử lý thêm theo yêu cầu
                product.setPrice(product.getPrice());
                product.setProductId(product.getProductId());
                product.setStockId(product.getStockId());
                product.setPhoto(product.getPhoto());
            }
            abate.setProducts(objectMapper.writeValueAsString(products));
        } else {
            abate.setProducts("[]");
        }

        abate.setProvinces(dto.getProvinces());
        abate.setDistrict(dto.getDistrict());
        abate.setWards(dto.getWards());
        abate.setAddress(dto.getAddress());

        abate.setAbateStatus(dto.getAbateStatus() != null ? dto.getAbateStatus() : 0);

        Timestamp now = Timestamp.from(Instant.now());
        abate.setCreatedAt(now);
        abate.setUpdatedAt(now);
        abate.setTxnRef(dto.getTxnRef());
        return abate;
    }
}
