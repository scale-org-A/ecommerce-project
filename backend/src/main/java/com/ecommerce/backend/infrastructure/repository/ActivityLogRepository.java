package com.ecommerce.backend.infrastructure.repository;

import com.ecommerce.backend.domain.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByRoleOrderByCreatedAtDesc(String role);
    List<ActivityLog> findByUserEmailOrderByCreatedAtDesc(String userEmail);
    List<ActivityLog> findTop50ByOrderByCreatedAtDesc();

    void deleteByUserEmail(String userEmail);
}
