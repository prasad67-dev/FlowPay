package com.cfs.flowpay.webhook;

import com.cfs.flowpay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "webhooks")
public class Webhook extends BaseEntity {

    @Column(nullable = false, unique = true, length = 48)
    public String eventId;

    @Column(nullable = false,length = 48)
    public String merchantId;

    @Column(length = 2048)
    public String url;

    @Column(nullable = false,length = 20)
    public String status="PENDING";

    @Column(nullable = false)
    public int attempts;

    @Column(length = 500)
    public String lastError;

    Instant nextAttempt=Instant.now();
}









