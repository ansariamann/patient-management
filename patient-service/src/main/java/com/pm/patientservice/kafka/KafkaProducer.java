package com.pm.patientservice.kafka;

import com.pm.patientservice.model.Patient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaProducer {
    private static final Logger log = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, byte[]> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public void sendEvent(Patient patient) {
        PatientEvent patientEvent = PatientEvent.newBuilder().setPatientId(patient.getId().toString())
                .setName(patient.getName())
                .setEmail(patient.getEmail())
                .setEventType("PATIENT_CREATED").build();
    try {
kafkaTemplate.send("patient", patientEvent.toByteArray());
    }catch (Exception e){
        log.error("Error sending event to kafka",patientEvent);
    }
    }

    public void sendUpdateEvent(Patient patient) {
        PatientEvent patientEvent = PatientEvent.newBuilder()
                .setPatientId(patient.getId().toString())
                .setName(patient.getName())
                .setEmail(patient.getEmail())
                .setEventType("PATIENT_UPDATED").build();
        try {
            kafkaTemplate.send("patient", patientEvent.toByteArray());
            log.info("Published PATIENT_UPDATED event for patient {}", patient.getId());
        } catch (Exception e) {
            log.error("Error sending update event to kafka: {}", e.getMessage());
        }
    }

    public void sendDeleteEvent(String patientId) {
        PatientEvent patientEvent = PatientEvent.newBuilder()
                .setPatientId(patientId)
                .setName("")
                .setEmail("")
                .setEventType("PATIENT_DELETED").build();
        try {
            kafkaTemplate.send("patient", patientEvent.toByteArray());
            log.info("Published PATIENT_DELETED event for patient {}", patientId);
        } catch (Exception e) {
            log.error("Error sending delete event to kafka: {}", e.getMessage());
        }
    }
}
