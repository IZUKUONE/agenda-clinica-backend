package com.agendaclinica.agenda_clinica_api.dto;

import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;
import com.agendaclinica.agenda_clinica_api.model.Doctor;
import com.agendaclinica.agenda_clinica_api.model.HealthInsurance;

import java.util.List;

public record DoctorDTO(
        Long id,
        String name,
        String specialty,
        String crm,
        List<String> healthInsurances,
        String unitName,
        String neighborhood,
        String city,
        String address,
        boolean inPerson,
        boolean telehealth) {

    public static DoctorDTO from(Doctor d) {
        ClinicUnit u = d.getClinicUnit();
        return new DoctorDTO(
                d.getId(),
                d.getName(),
                d.getSpecialty().getName(),
                d.getCrm(),
                d.getHealthInsurances().stream().map(HealthInsurance::getName).sorted().toList(),
                u != null ? u.getName() : null,
                u != null ? u.getNeighborhood() : null,
                u != null ? u.getCity() : null,
                u != null ? u.getAddress() : null,
                d.isInPerson(),
                d.isTelehealth());
    }
}
