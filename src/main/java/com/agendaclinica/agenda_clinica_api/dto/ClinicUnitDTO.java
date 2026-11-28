package com.agendaclinica.agenda_clinica_api.dto;
import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;

public record ClinicUnitDTO(Long id, String name, String neighborhood, String city, String address) {
    public static ClinicUnitDTO from(ClinicUnit u) {
        return new ClinicUnitDTO(u.getId(), u.getName(), u.getNeighborhood(), u.getCity(), u.getAddress());
    }
}
