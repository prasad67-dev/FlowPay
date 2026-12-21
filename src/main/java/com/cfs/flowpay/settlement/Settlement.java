package com.cfs.flowpay.settlement;


import com.cfs.flowpay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name="settlements",uniqueConstraints =
@UniqueConstraint(columnNames = {"merchantId","idempotencyKey"}))
public class Settlement extends BaseEntity {

    @Column(nullable = false,length=48)
    public String merchantId;

    @Column(nullable = false,length=48)
    public String idempotencyKey;

    @Column(nullable = false)
    public long amount;

    @Column(nullable = false,length=48)
    public String status="SETTLED";

    @Column( length = 30)
    public String bankCode;

    @Column(length = 100)
    public String bankName;

    @Column( length = 30)
    public String bankAccountNumber;
}
