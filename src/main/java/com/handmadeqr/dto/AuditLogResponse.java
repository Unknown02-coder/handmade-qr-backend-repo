package com.handmadeqr.dto;

import com.handmadeqr.entity.AuditLog;
import java.time.LocalDateTime;

public record AuditLogResponse(
        Long auditLogId,
        Long adminUserId,
        String adminEmail,
        String adminNickname,
        String action,
        String targetType,
        Long targetId,
        String description,
        LocalDateTime createdAt
) {
    public static AuditLogResponse from(AuditLog auditLog) {
        return new AuditLogResponse(
                auditLog.getId(),
                auditLog.getAdminUser().getId(),
                auditLog.getAdminUser().getEmail(),
                auditLog.getAdminUser().getNickname(),
                auditLog.getAction(),
                auditLog.getTargetType(),
                auditLog.getTargetId(),
                auditLog.getDescription(),
                auditLog.getCreatedAt()
        );
    }
}
