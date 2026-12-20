//package com.cfs.flowpay.kafka;
//
//
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Component;
//
//@Component
//@ConditionalOnProperty(name = "app.kafka-enabled", havingValue = "true")
//public class EventListener {
//    private final EventConsumerService service;
//
//    public EventListener(EventConsumerService s) {
//        service = s;
//    }
//
//    @KafkaListener(topics = KafkaConfig.TOPIC)
//    public void onEvent(String eventId) {
//        service.consume(eventId);
//    }
//}


package com.cfs.flowpay.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.kafka-enabled",
        havingValue = "true"
)
public class EventListener {

    private static final Logger log =
            LoggerFactory.getLogger(EventListener.class);

    private final EventConsumerService service;

    public EventListener(EventConsumerService service) {
        this.service = service;
    }

    @KafkaListener(topics = KafkaConfig.TOPIC)
    public void onEvent(String eventId) {

        log.info("Received Kafka event: {}", eventId);

        service.consume(eventId);

        log.info("Successfully consumed Kafka event: {}", eventId);
    }
}
