package com.ecommerce.backend.application.service;

import com.ecommerce.backend.domain.entity.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    List<Product> getAllActiveProducts();
    Product getProductById(Long id);
    Product createProduct(Product product, Long storeId);
    Product updateProduct(Long id, Product updated, Long storeId);
    void deleteProduct(Long id, Long storeId);
    List<Product> getProductsByStore(Long storeId);
    List<Product> getLowStockProducts(Long storeId, int threshold);

    List<Product> searchProducts(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long storeId,
            Double minRating,
            String sortBy);
}