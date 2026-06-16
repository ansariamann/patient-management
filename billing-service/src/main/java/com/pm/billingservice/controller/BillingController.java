package com.pm.billingservice.controller;

import com.pm.billingservice.dto.BillingAccountResponseDTO;
import com.pm.billingservice.dto.StatusUpdateRequestDTO;
import com.pm.billingservice.service.BillingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/billing")
@Tag(name = "Billing", description = "API for managing billing accounts")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping
    @Operation(summary = "Get all billing accounts")
    public ResponseEntity<List<BillingAccountResponseDTO>> getAllBillingAccounts() {
        List<BillingAccountResponseDTO> accounts = billingService.getAllBillingAccounts();
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get billing account by patient ID")
    public ResponseEntity<BillingAccountResponseDTO> getBillingAccountByPatientId(
            @PathVariable String patientId) {
        BillingAccountResponseDTO account =
                billingService.getBillingAccountByPatientId(patientId);
        return ResponseEntity.ok(account);
    }

    @PostMapping
    @Operation(summary = "Create billing account")
    public ResponseEntity<BillingAccountResponseDTO> createBillingAccount(
            @Valid @RequestBody com.pm.billingservice.dto.BillingAccountCreateRequestDTO request) {
        BillingAccountResponseDTO account = billingService.createBillingAccount(
                request.getPatientId(),
                request.getName(),
                request.getEmail()
        );
        return ResponseEntity.ok(account);
    }

    @PutMapping("/{patientId}/status")
    @Operation(summary = "Update billing account status")
    public ResponseEntity<BillingAccountResponseDTO> updateAccountStatus(
            @PathVariable String patientId,
            @Valid @RequestBody StatusUpdateRequestDTO request) {
        BillingAccountResponseDTO account =
                billingService.updateAccountStatus(patientId, request.getStatus());
        return ResponseEntity.ok(account);
    }
}
