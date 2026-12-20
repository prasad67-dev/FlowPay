
package com.cfs.flowpay.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = {"app.jobs-enabled", "app.kafka-enabled"},
        havingValue = "true"
)
public class DatabaseEventJobs {

    @Value("${app.jobs-enabled:true}")
    private boolean jobsEnabled;

    private static final Logger log =
            LoggerFactory.getLogger(DatabaseEventJobs.class);

    private final EventRepository events;
    private final EventConsumerService consumerService;

    public DatabaseEventJobs(
            EventRepository events,
            EventConsumerService consumerService
    ) {
        this.events = events;
        this.consumerService = consumerService;
    }

    @Scheduled(fixedDelay = 3000)
    public void processPendingEvents() {

        if (!jobsEnabled) {
            return;
        }

        for (Event event :
                events.findTop50ByConsumedAtIsNullOrderByCreatedAtAsc()) {

            try {
                consumerService.consume(event.id);

                log.info(
                        "Database event processed: {}",
                        event.id
                );

            } catch (Exception ex) {

                log.error(
                        "Database event processing failed: {}",
                        event.id,
                        ex
                );
            }
        }
    }
}
