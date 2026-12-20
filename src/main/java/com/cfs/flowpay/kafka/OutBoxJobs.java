
package com.cfs.flowpay.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(
        name = {"app.jobs-enabled", "app.kafka-enabled"},
        havingValue = "true"
)
public class OutBoxJobs {

    private static final Logger log =
            LoggerFactory.getLogger(OutBoxJobs.class);

    private final EventRepository repo;

    private final OutBoXPublisher publisher;

    public OutBoxJobs(
            EventRepository repo,
            OutBoXPublisher publisher
    ) {
        this.repo = repo;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelay = 3000)
    public void publish() {

        for (Event e : repo.findPendingEvents(Instant.now())) {

            try {

                publisher.publish(e.id);

            } catch (Exception ex) {

                log.error(
                        "Outbox processing failed for event {}",
                        e.id,
                        ex
                );

                break;
            }
        }
    }
}
