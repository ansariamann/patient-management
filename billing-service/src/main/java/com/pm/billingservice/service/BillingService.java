package com.pm.billingservice.service;

import com.pm.billingservice.dto.BillingAccountResponseDTO;
import com.pm.billingservice.exception.BillingAccountNotFoundException;
import com.pm.billingservice.kafka.BillingKafkaProducer;
import com.pm.billingservice.mapper.BillingAccountMapper;
import com.pm.billingservice.model.BillingAccount;
import com.pm.billingservice.model.BillingAccountStatus;
import com.pm.billingservice.repository.BillingAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BillingService {

    private static final Logger log = LoggerFactory.getLogger(BillingService.class);
    private final BillingAccountRepository billingAccountRepository;
    private final BillingKafkaProducer billingKafkaProducer;

    public BillingService(BillingAccountRepository billingAccountRepository,
                          BillingKafkaProducer billingKafkaProducer) {
        this.billingAccountRepository = billingAccountRepository;
        this.billingKafkaProducer = billingKafkaProducer;
    }

    public BillingAccountResponseDTO createBillingAccount(String patientId, String name,
                                                          String email) {
        if (billingAccountRepository.existsByPatientId(patientId)) {
            log.info("Billing account already exists for patient {}, skipping creation",
                    patientId);
            BillingAccount existing = billingAccountRepository.findByPatientId(patientId)
                    .orElseThrow();
            return BillingAccountMapper.toDto(existing);
        }

        BillingAccount account = new BillingAccount();
        account.setPatientId(patientId);
        account.setPatientName(name);
        account.setPatientEmail(email);
        account.setStatus(BillingAccountStatus.ACTIVE);

        BillingAccount saved = billingAccountRepository.save(account);
        log.info("Created billing account {} for patient {}", saved.getId(), patientId);

        billingKafkaProducer.sendBillingEvent(saved, "ACCOUNT_CREATED");

        return BillingAccountMapper.toDto(saved);
    }

    public BillingAccountResponseDTO getBillingAccountByPatientId(String patientId) {
        BillingAccount account = billingAccountRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BillingAccountNotFoundException(
                        "Billing account not found for patient: " + patientId));
        return BillingAccountMapper.toDto(account);
    }

    public List<BillingAccountResponseDTO> getAllBillingAccounts() {
        return billingAccountRepository.findAll()
                .stream()
                .map(BillingAccountMapper::toDto)
                .toList();
    }

    public BillingAccountResponseDTO updateAccountStatus(String patientId, String newStatus) {
        BillingAccount account = billingAccountRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BillingAccountNotFoundException(
                        "Billing account not found for patient: " + patientId));

        BillingAccountStatus status;
        try {
            status = BillingAccountStatus.valueOf(newStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid status: " + newStatus
                            + ". Valid values: ACTIVE, SUSPENDED, CLOSED");
        }

        account.setStatus(status);
        BillingAccount updated = billingAccountRepository.save(account);
        log.info("Updated billing account status for patient {} to {}",
                patientId, newStatus);

        billingKafkaProducer.sendBillingEvent(updated, "ACCOUNT_UPDATED");

        return BillingAccountMapper.toDto(updated);
    }

    public void handlePatientUpdate(String patientId, String name, String email) {
        billingAccountRepository.findByPatientId(patientId).ifPresentOrElse(
                account -> {
                    account.setPatientName(name);
                    account.setPatientEmail(email);
                    BillingAccount updated = billingAccountRepository.save(account);
                    log.info("Synced patient info update for billing account {}",
                            updated.getId());
                    billingKafkaProducer.sendBillingEvent(updated, "ACCOUNT_UPDATED");
                },
                () -> log.warn("No billing account found for patient {} during update",
                        patientId)
        );
    }

    public void handlePatientDeletion(String patientId) {
        billingAccountRepository.findByPatientId(patientId).ifPresentOrElse(
                account -> {
                    account.setStatus(BillingAccountStatus.CLOSED);
                    BillingAccount closed = billingAccountRepository.save(account);
                    log.info("Closed billing account {} due to patient {} deletion",
                            closed.getId(), patientId);
                    billingKafkaProducer.sendBillingEvent(closed, "ACCOUNT_CLOSED");
                },
                () -> log.warn("No billing account found for patient {} during deletion",
                        patientId)
        );
    }

    public boolean accountExistsForPatient(String patientId) {
        return billingAccountRepository.existsByPatientId(patientId);
    }
}
