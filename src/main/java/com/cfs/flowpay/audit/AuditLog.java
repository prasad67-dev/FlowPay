
package com.cfs.flowpay.audit;

import com.cfs.flowpay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_logs")
public class AuditLog extends BaseEntity {

    @Column(nullable = false, length = 48)
    public String merchantId;

    @Column(nullable = false, length = 50)
    public String action;

    @Column(nullable = false, length = 48)
    public String referenceId;

    @Column(length = 500)
    public String description;
}
