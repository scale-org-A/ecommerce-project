package com.ecommerce.backend.infrastructure.repository;

import com.ecommerce.backend.domain.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductIdAndIsApprovedTrue(Long productId);

    @Query(
            "SELECT r FROM Review r JOIN FETCH r.user JOIN FETCH r.product "
                    + "WHERE r.user.id = :userId")
    List<Review> findByUserId(@Param("userId") Long userId);

    @Query(
            "SELECT r FROM Review r JOIN FETCH r.user JOIN FETCH r.product "
                    + "WHERE r.product.store.id = :storeId")
    List<Review> findByStoreId(@Param("storeId") Long storeId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Review r WHERE r.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}