package com.pm.billingservice.dto;

import jakarta.validation.constraints.NotBlank;

public class BillingAccountCreateRequestDTO {

    @NotBlank(message = "patientId is required")
    private String patientId;

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "email is required")
    private String email;

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
