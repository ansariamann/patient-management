package com.pm.billingservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import com.pm.billingservice.service.BillingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class PatientKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(PatientKafkaConsumer.class);
    private final BillingService billingService;

    public PatientKafkaConsumer(BillingService billingService) {
        this.billingService = billingService;
    }

    @KafkaListener(topics = "patient", groupId = "billing-service")
    public void consumePatientEvent(byte[] event) {
        try {
            PatientEvent patientEvent = PatientEvent.parseFrom(event);
            log.info("Received patient event [type={}, patientId={}, name={}]",
                    patientEvent.getEventType(), patientEvent.getPatientId(),
                    patientEvent.getName());

            switch (patientEvent.getEventType()) {
                case "PATIENT_CREATED":
                    // Handled via gRPC synchronously, but serve as idempotent fallback
                    if (!billingService.accountExistsForPatient(patientEvent.getPatientId())) {
                        log.info("Creating billing account via Kafka fallback for patient {}",
                                patientEvent.getPatientId());
                        billingService.createBillingAccount(
                                patientEvent.getPatientId(),
                                patientEvent.getName(),
                                patientEvent.getEmail());
                    }
                    break;

                case "PATIENT_UPDATED":
                    billingService.handlePatientUpdate(
                            patientEvent.getPatientId(),
                            patientEvent.getName(),
                            patientEvent.getEmail());
                    break;

                case "PATIENT_DELETED":
                    billingService.handlePatientDeletion(patientEvent.getPatientId());
                    break;

                default:
                    log.warn("Unknown patient event type: {}", patientEvent.getEventType());
            }

        } catch (InvalidProtocolBufferException e) {
            log.error("Error deserializing patient event: {}", e.getMessage());
        }
    }
}
