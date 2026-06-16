package com.pm.billingservice.kafka;

import billing.events.BillingEvent;
import com.pm.billingservice.model.BillingAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BillingKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(BillingKafkaProducer.class);
    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    public BillingKafkaProducer(KafkaTemplate<String, byte[]> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendBillingEvent(BillingAccount account, String eventType) {
        BillingEvent event = BillingEvent.newBuilder()
                .setAccountId(account.getId().toString())
                .setPatientId(account.getPatientId())
                .setStatus(account.getStatus().name())
                .setEventType(eventType)
                .build();
        try {
            kafkaTemplate.send("billing", event.toByteArray());
            log.info("Published billing event [type={}, accountId={}, patientId={}]",
                    eventType, account.getId(), account.getPatientId());
        } catch (Exception e) {
            log.error("Error sending billing event to Kafka: {}", e.getMessage());
        }
    }
}
