
package com.cfs.flowpay.kafka;

import jakarta.transaction.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@ConditionalOnProperty(
        name = "app.kafka-enabled",
        havingValue = "true"
)
public class OutBoXPublisher {

    private final EventRepository repo;

    private final KafkaTemplate<String, String> kafka;

    public OutBoXPublisher(
            EventRepository repo,
            KafkaTemplate<String, String> kafka
    ) {
        this.repo = repo;
        this.kafka = kafka;
    }

    @Transactional
    public void publish(String id) {

        Event e = repo.lockById(id).orElseThrow();

        if (e.publishedAt != null) {
            return;
        }

        e.publishAttempts++;
        e.lastAttemptAt = Instant.now();

        try {

            kafka.send(
                    KafkaConfig.TOPIC,
                    e.merchantId,
                    e.id
            ).get(12, TimeUnit.SECONDS);

            e.publishedAt = Instant.now();
            e.nextAttemptAt = null;
            e.lastPublishError = null;

        } catch (Exception ex) {

            e.lastPublishError = ex.getClass().getSimpleName()
                    + ": " + ex.getMessage();

            // Exponential backoff: 5, 10, 20, 40... seconds.
            long delay = Math.min(
                    300L,
                    5L << Math.min(e.publishAttempts - 1, 6)
            );

            e.nextAttemptAt = Instant.now().plusSeconds(delay);
        }
    }
}
