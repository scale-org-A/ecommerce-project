package com.ecommerce.backend.infrastructure.repository;

import com.ecommerce.backend.domain.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {

    @Query("SELECT cp FROM CustomerProfile cp WHERE cp.user.id = :userId")
    Optional<CustomerProfile> findByUserId(@Param("userId") Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM CustomerProfile cp WHERE cp.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
