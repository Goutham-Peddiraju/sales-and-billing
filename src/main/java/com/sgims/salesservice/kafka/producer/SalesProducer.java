package com.sgims.salesservice.kafka.producer;

import com.sgims.salesservice.kafka.event.SaleCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class SalesProducer {

    private static final Logger log = LoggerFactory.getLogger(SalesProducer.class);

    private final KafkaTemplate<String, SaleCompletedEvent> kafkaTemplate;

    @Value("${app.kafka.topics.sales:sales-topic}")
    private String salesTopic;

    public SalesProducer(KafkaTemplate<String, SaleCompletedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishSaleCompleted(SaleCompletedEvent event) {
        log.info("Publishing sale completed event for saleId={}", event.getSaleId());
        kafkaTemplate.send(salesTopic, String.valueOf(event.getSaleId()), event);
    }
}
