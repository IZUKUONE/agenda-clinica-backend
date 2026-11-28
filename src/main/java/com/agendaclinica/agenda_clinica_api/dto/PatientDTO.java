package com.agendaclinica.agenda_clinica_api.dto;

import com.agendaclinica.agenda_clinica_api.model.Patient;

public record PatientDTO(Long id, String name, String email, String phone) {
    public static PatientDTO from(Patient p) {
        return new PatientDTO(p.getId(), p.getName(), p.getEmail(), p.getPhone());
    }
}
