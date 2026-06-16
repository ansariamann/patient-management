package com.pm.patientservice.service;

import billing.BillingServiceGrpc;
import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.exception.EmailAlreadyExistsException;
import com.pm.patientservice.exception.PatientNotFoundException;
import com.pm.patientservice.grpc.BillingServiceGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.PatientRepository;

import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

    public PatientService(PatientRepository patientRepository , BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }
    public List<PatientResponseDTO> getPatients(){
        List<Patient> patients = patientRepository.findAll();

        return patients.stream().map(PatientMapper::toDto).toList();
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO){
        if(patientRepository.existsByEmail((patientRequestDTO.getEmail()))){
            throw new EmailAlreadyExistsException("A patient with this id exists"+ patientRequestDTO.getEmail());
        }
        Patient pt = patientRepository.save(PatientMapper.toModel(patientRequestDTO));
        try {
            billingServiceGrpcClient.createBillingAccount(pt.getId().toString(),pt.getName(),pt.getEmail());
        } catch (Exception e) {
            log.error("Failed to create billing account via gRPC for patient {}: {}. Downstream billing account will be synced via Kafka event.", 
                    pt.getId(), e.getMessage());
        }
        kafkaProducer.sendEvent(pt);
        return PatientMapper.toDto(pt);
    }
    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO){
        Patient patient=patientRepository.findById(id).orElseThrow(()-> new PatientNotFoundException("patient not fount with id :"+id));
        if(patientRepository.existsByEmailAndIdNot((patientRequestDTO.getEmail()),id)){
            throw new EmailAlreadyExistsException("A patient with this id exists"+ patientRequestDTO.getEmail());
        }
        patient.setName(patientRequestDTO.getName());
        patient.setEmail(patientRequestDTO.getEmail());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
        Patient updatedPatient = patientRepository.save(patient);
        kafkaProducer.sendUpdateEvent(updatedPatient);
        return PatientMapper.toDto(updatedPatient);
    }

    public void deletePatient(UUID id){
        patientRepository.deleteById(id);
        kafkaProducer.sendDeleteEvent(id.toString());
    }
}
