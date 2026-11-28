package com.agendaclinica.agenda_clinica_api.dto;

import com.agendaclinica.agenda_clinica_api.model.HealthInsurance;

public record HealthInsuranceDTO(Long id, String name) {
    public static HealthInsuranceDTO from(HealthInsurance entity) {
        return new HealthInsuranceDTO(entity.getId(), entity.getName());
    }
}
