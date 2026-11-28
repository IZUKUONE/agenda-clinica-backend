package com.agendaclinica.agenda_clinica_api.dto;

import com.agendaclinica.agenda_clinica_api.model.Specialty;

public record SpecialtyDTO(Long id, String name, String description) {
    public static SpecialtyDTO from(Specialty entity) {
        return new SpecialtyDTO(entity.getId(), entity.getName(), entity.getDescription());
    }
}
