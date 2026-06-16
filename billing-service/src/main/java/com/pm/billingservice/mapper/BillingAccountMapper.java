package com.pm.billingservice.mapper;

import com.pm.billingservice.dto.BillingAccountResponseDTO;
import com.pm.billingservice.model.BillingAccount;

public class BillingAccountMapper {

    public static BillingAccountResponseDTO toDto(BillingAccount account) {
        BillingAccountResponseDTO dto = new BillingAccountResponseDTO();
        dto.setId(account.getId().toString());
        dto.setPatientId(account.getPatientId());
        dto.setPatientName(account.getPatientName());
        dto.setPatientEmail(account.getPatientEmail());
        dto.setStatus(account.getStatus().name());
        dto.setBalance(account.getBalance());
        dto.setCreatedDate(account.getCreatedDate().toString());
        if (account.getUpdatedDate() != null) {
            dto.setUpdatedDate(account.getUpdatedDate().toString());
        }
        return dto;
    }
}
