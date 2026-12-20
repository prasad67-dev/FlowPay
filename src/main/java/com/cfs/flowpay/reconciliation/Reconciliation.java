
package com.cfs.flowpay.reconciliation;

import com.cfs.flowpay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "reconciliations")
public class Reconciliation extends BaseEntity {

    @Column(nullable = false, length = 48)
    public String merchantId;

    @Column(nullable = false, length = 48)
    public String referenceId;

    @Column(nullable = false, length = 20)
    public String referenceType;

    @Column(nullable = false)
    public long expectedAmount;

    @Column(nullable = false)
    public long actualAmount;

    @Column(nullable = false)
    public int entryCount;

    @Column(nullable = false, length = 30)
    public String status;

    @Column(length = 500)
    public String details;
}
