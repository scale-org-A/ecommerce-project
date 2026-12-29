package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.exception.UnauthorizedException;
import com.ecommerce.backend.application.service.ProductService;
import com.ecommerce.backend.domain.entity.Category;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.entity.Store;
import com.ecommerce.backend.infrastructure.repository.CategoryRepository;
import com.ecommerce.backend.infrastructure.repository.ProductRepository;
import com.ecommerce.backend.infrastructure.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public List<Product> getAllActiveProducts() {
        return productRepository.findByIsActiveTrueAndIsDeletedFalse();
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + id));
    }

    @Override
    public Product createProduct(Product product, Long storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Mağaza bulunamadı: " + storeId));
        product.setStore(store);
        resolveCategory(product);
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Long id, Product updated, Long storeId) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + id));

        // AV-05 önlemi: sadece kendi mağazasının ürününü güncelleyebilir
        if (!existing.getStore().getId().equals(storeId)) {
            throw new UnauthorizedException("Bu ürünü güncelleme yetkiniz yok");
        }

        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setUnitPrice(updated.getUnitPrice());
        existing.setStockQuantity(updated.getStockQuantity());
        existing.setIsActive(updated.getIsActive());
        resolveCategory(updated);
        existing.setCategory(updated.getCategory());

        return productRepository.save(existing);
    }

    @Override
    public void deleteProduct(Long id, Long storeId) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + id));

        // AV-05 önlemi: sadece kendi mağazasının ürününü silebilir
        if (!existing.getStore().getId().equals(storeId)) {
            throw new UnauthorizedException("Bu ürünü silme yetkiniz yok");
        }

        // Soft delete
        existing.setIsDeleted(true);
        productRepository.save(existing);
    }

    @Override
    public List<Product> getProductsByStore(Long storeId) {
        return productRepository.findByStoreIdAndIsDeletedFalse(storeId);
    }

    @Override
    public List<Product> getLowStockProducts(Long storeId, int threshold) {
        return productRepository.findByStoreIdAndIsDeletedFalse(storeId)
                .stream()
                .filter(p -> p.getStockQuantity() <= threshold)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> searchProducts(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long storeId,
            Double minRating,
            String sortBy) {
        List<Product> products =
                productRepository.searchProducts(search, categoryId, minPrice, maxPrice, minRating, storeId);

        if (sortBy == null) {
            return products;
        }

        return switch (sortBy) {
            case "price_asc" -> products.stream()
                    .sorted(Comparator.comparing(Product::getUnitPrice))
                    .collect(Collectors.toList());
            case "price_desc" -> products.stream()
                    .sorted(Comparator.comparing(Product::getUnitPrice).reversed())
                    .collect(Collectors.toList());
            case "name_asc" -> products.stream()
                    .sorted(Comparator.comparing(Product::getName))
                    .collect(Collectors.toList());
            default -> products;
        };
    }

    /**
     * JSON'dan gelen {@code categoryId} geçici Category referansını veritabanındaki kayda çevirir (yoksa hata).
     */
    private void resolveCategory(Product product) {
        if (product.getCategory() == null || product.getCategory().getId() == null) {
            product.setCategory(null);
            return;
        }
        Long categoryId = product.getCategory().getId();
        Category managed =
                categoryRepository
                        .findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı: " + categoryId));
        product.setCategory(managed);
    }
}