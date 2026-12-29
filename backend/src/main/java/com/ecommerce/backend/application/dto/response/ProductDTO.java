package com.ecommerce.backend.application.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDTO {
    private Long id;
    private String sku;
    private String name;
    private String description;
    private BigDecimal unitPrice;
    private Integer stockQuantity;
    private Boolean isActive;
    private Long storeId;
    private String storeName;
    private Long categoryId;
    private String categoryName;
    private LocalDateTime createdAt;
}
