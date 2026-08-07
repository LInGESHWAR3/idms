package com.trunova.idms.service;

import com.trunova.idms.model.AuditLog;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void log(User user, String action, String entityType,
                    Long entityId, String description, HttpServletRequest request) {
        AuditLog log = AuditLog.builder()
            .user(user)
            .action(action)
            .entityType(entityType)
            .entityId(entityId)
            .description(description)
            .ipAddress(request != null ? getClientIp(request) : null)
            .userAgent(request != null ? request.getHeader("User-Agent") : null)
            .build();
        auditLogRepository.save(log);
    }

    private String getClientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        return (xff != null && !xff.isEmpty()) ? xff.split(",")[0].trim() : req.getRemoteAddr();
    }
}
