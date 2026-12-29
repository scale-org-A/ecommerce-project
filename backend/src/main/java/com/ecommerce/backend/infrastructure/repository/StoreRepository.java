package com.ecommerce.backend.infrastructure.repository;

import com.ecommerce.backend.domain.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {

    @Query("SELECT s FROM Store s JOIN FETCH s.owner WHERE s.owner.id = :ownerId")
    List<Store> findByOwnerId(@Param("ownerId") Long ownerId);

    @Query("SELECT s FROM Store s JOIN FETCH s.owner")
    List<Store> findAllWithOwner();

    @Query("SELECT s FROM Store s JOIN FETCH s.owner WHERE s.id = :id")
    Optional<Store> findByIdWithOwner(@Param("id") Long id);
}
