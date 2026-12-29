package com.ecommerce.backend.application.service;

import com.ecommerce.backend.domain.entity.ActivityLog;
import com.ecommerce.backend.infrastructure.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public void log(String action, String userEmail, String role, String details) {
        ActivityLog log = new ActivityLog();
        log.setAction(action);
        log.setUserEmail(userEmail);
        log.setRole(role);
        log.setDetails(details);
        activityLogRepository.save(log);

        // WebSocket ile admin'e gönder
        messagingTemplate.convertAndSend("/topic/activity", log);
    }

    public List<ActivityLog> getRecentLogs() {
        return activityLogRepository.findTop50ByOrderByCreatedAtDesc();
    }
}
