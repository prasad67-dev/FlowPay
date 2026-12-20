
package com.cfs.flowpay.audit;

import java.time.Instant;

public record AuditLogResponse(
        String id,
        String action,
        String referenceId,
        String description,
        Instant createdAt
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(
                log.id,
                log.action,
                log.referenceId,
                log.description,
                log.createdAt
        );
    }
}
