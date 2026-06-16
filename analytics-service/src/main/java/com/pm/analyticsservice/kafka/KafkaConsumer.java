package com.pm.analyticsservice.kafka;

import billing.events.BillingEvent;
import com.google.protobuf.InvalidProtocolBufferException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaConsumer {
    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);

    @KafkaListener(topics="patient",groupId = "analytics-service")
    public void consumePatientEvent(byte[] event){
        try {
            PatientEvent patientEvent = PatientEvent.parseFrom(event);
            log.info("Received Patient Event [type={}, PatientId={}, PatientName={}, PatientEmail={}]",
                    patientEvent.getEventType(), patientEvent.getPatientId(),
                    patientEvent.getName(), patientEvent.getEmail());
        } catch (InvalidProtocolBufferException e) {
            log.error("Error deserializing patient event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics="billing",groupId = "analytics-service")
    public void consumeBillingEvent(byte[] event){
        try {
            BillingEvent billingEvent = BillingEvent.parseFrom(event);
            log.info("Received Billing Event [type={}, accountId={}, patientId={}, status={}]",
                    billingEvent.getEventType(), billingEvent.getAccountId(),
                    billingEvent.getPatientId(), billingEvent.getStatus());
        } catch (InvalidProtocolBufferException e) {
            log.error("Error deserializing billing event: {}", e.getMessage());
        }
    }
}
