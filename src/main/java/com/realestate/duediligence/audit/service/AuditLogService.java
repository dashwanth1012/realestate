package com.realestate.duediligence.audit.service;

import com.realestate.duediligence.audit.entity.AuditEventType;
import com.realestate.duediligence.audit.entity.AuditLog;
import com.realestate.duediligence.audit.repository.AuditLogRepository;
import com.realestate.duediligence.common.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void logEvent(UUID userId, AuditEventType eventType, String description, HttpServletRequest request) {
        try {
            String ipAddress = SecurityUtils.getClientIpAddress(request);
            String userAgent = SecurityUtils.getUserAgent(request);

            AuditLog auditLog = AuditLog.builder()
                    .userId(userId)
                    .eventType(eventType)
                    .description(description)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.info("Audit log recorded: event={}, userId={}, ip={}", eventType, userId, ipAddress);
        } catch (Exception e) {
            log.error("Failed to record audit log: event={}, userId={}", eventType, userId, e);
        }
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getUserAuditLogs(UUID userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }
}
