package com.ecommerce.backend.infrastructure.repository;

import com.ecommerce.backend.domain.entity.Return;
import com.ecommerce.backend.domain.enums.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReturnRepository extends JpaRepository<Return, Long> {
    List<Return> findByUserId(Long userId);

    void deleteByUserId(Long userId);

    List<Return> findByOrderStoreId(Long storeId);

    List<Return> findByStatus(ReturnStatus status);

    @Query(
            "SELECT DISTINCT r FROM Return r JOIN FETCH r.user JOIN FETCH r.order o "
                    + "JOIN FETCH o.items i JOIN FETCH i.product WHERE r.id = :id")
    Optional<Return> findReturnByIdWithOrderItemsAndProducts(@Param("id") Long id);
}
