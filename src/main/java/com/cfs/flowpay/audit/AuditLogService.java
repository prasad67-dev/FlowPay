
package com.cfs.flowpay.audit;

import com.cfs.flowpay.common.Ids;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void record(
            String merchantId,
            String action,
            String referenceId,
            String description
    ) {
        AuditLog log = new AuditLog();

        log.id = Ids.next("aud");
        log.merchantId = merchantId;
        log.action = action;
        log.referenceId = referenceId;
        log.description = description;

        repository.save(log);
    }
}
