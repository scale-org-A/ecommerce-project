package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.response.ProductDTO;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.application.service.ProductService;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final UserRepository userRepository;
    private final MapperService mapperService;

    @Operation(summary = "Tüm aktif ürünleri listele")
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        return ResponseEntity.ok(
            productService.getAllActiveProducts()
                .stream()
                .map(mapperService::toProductDTO)
                .collect(Collectors.toList())
        );
    }

    @Operation(summary = "Ürün ara, filtrele ve sırala")
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(
                productService
                        .searchProducts(search, categoryId, minPrice, maxPrice, storeId, minRating, sortBy)
                        .stream()
                        .map(mapperService::toProductDTO)
                        .collect(Collectors.toList()));
    }

    @Operation(summary = "Ürün detayı getir")
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(mapperService.toProductDTO(productService.getProductById(id)));
    }

    @Operation(summary = "Yeni ürün ekle", description = "Sadece CORPORATE rolü")
    @PostMapping
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<ProductDTO> createProduct(
            @RequestBody Product product,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toProductDTO(
            productService.createProduct(product, user.getStore().getId())
        ));
    }

    @Operation(summary = "Ürün güncelle", description = "Sadece kendi mağazasının ürünü")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @RequestBody Product product,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(mapperService.toProductDTO(
            productService.updateProduct(id, product, user.getStore().getId())
        ));
    }

    @Operation(summary = "Ürün sil", description = "Soft delete - veritabanından silinmez")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CORPORATE', 'ADMIN')")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        productService.deleteProduct(id, user.getStore().getId());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Mağazanın ürünlerini listele")
    @GetMapping("/store")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<ProductDTO>> getStoreProducts(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
            productService.getProductsByStore(user.getStore().getId())
                .stream()
                .map(mapperService::toProductDTO)
                .collect(Collectors.toList())
        );
    }

    @Operation(summary = "Düşük stoklu ürünleri listele")
    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<ProductDTO>> getLowStock(
            @RequestParam(defaultValue = "10") int threshold,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(
            productService.getLowStockProducts(user.getStore().getId(), threshold)
                .stream()
                .map(mapperService::toProductDTO)
                .collect(Collectors.toList())
        );
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }
}