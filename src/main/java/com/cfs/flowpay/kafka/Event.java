
package com.cfs.flowpay.kafka;

import com.cfs.flowpay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "events")
public class Event extends BaseEntity {

    @Column(nullable = false, length = 48)
    public String merchantId;

    @Column(nullable = false, length = 60)
    public String type;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String payload;

    @Column(nullable = false)
    public int version = 1;

    public Instant publishedAt;

    public Instant consumedAt;

    @Column(nullable = false)
    public int publishAttempts = 0;

    public Instant lastAttemptAt;

    public Instant nextAttemptAt;

    @Column(columnDefinition = "TEXT")
    public String lastPublishError;
}
