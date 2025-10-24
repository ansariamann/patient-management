package com.pm.patientservice.mapper;

import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.model.Patient;

import java.time.LocalDate;

public class PatientMapper {
    public static PatientResponseDTO toDto(Patient p){
        PatientResponseDTO dto = new PatientResponseDTO();
        dto.setId(p.getId().toString());
        dto.setName(p.getName());
        dto.setAddress(p.getAddress());
        dto.setEmail(p.getEmail());
        dto.setDateOfBirth(p.getDateOfBirth().toString());
        return dto;
    }

    public static Patient toModel(PatientRequestDTO patientRequestDTO){
Patient p = new Patient();
p.setName(patientRequestDTO.getName());
p.setAddress(patientRequestDTO.getAddress());
p.setEmail(patientRequestDTO.getEmail());
p.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
p.setRegisteredDate(LocalDate.parse(patientRequestDTO.getRegisteredDate()));
return p;
    }
}
