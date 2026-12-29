package com.ecommerce.backend.infrastructure.repository;

import com.ecommerce.backend.domain.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p JOIN FETCH p.store LEFT JOIN FETCH p.category WHERE p.store.id = :storeId AND p.isDeleted = false")
    List<Product> findByStoreIdAndIsDeletedFalse(@Param("storeId") Long storeId);

    @Query("SELECT p FROM Product p JOIN FETCH p.store LEFT JOIN FETCH p.category WHERE p.isActive = true AND p.isDeleted = false")
    List<Product> findByIsActiveTrueAndIsDeletedFalse();

    @Query("SELECT p FROM Product p JOIN FETCH p.store LEFT JOIN FETCH p.category WHERE p.id = :id")
    Optional<Product> findById(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Product p JOIN FETCH p.store LEFT JOIN FETCH p.category WHERE p.id IN :ids")
    List<Product> findByIdsWithStore(@Param("ids") Collection<Long> ids);

    @Query("SELECT p FROM Product p JOIN FETCH p.store LEFT JOIN FETCH p.category "
            + "WHERE p.isActive = true AND p.isDeleted = false "
            + "AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:categoryId IS NULL OR p.category.id = :categoryId) "
            + "AND (:minPrice IS NULL OR p.unitPrice >= :minPrice) "
            + "AND (:maxPrice IS NULL OR p.unitPrice <= :maxPrice) "
            + "AND (:minRating IS NULL OR "
            + "    (SELECT AVG(r.starRating) FROM Review r WHERE r.product.id = p.id) >= :minRating) "
            + "AND (:storeId IS NULL OR p.store.id = :storeId)")
    List<Product> searchProducts(
            @Param("search") String search,
            @Param("categoryId") Long categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minRating") Double minRating,
            @Param("storeId") Long storeId);
}
