package com.agendaclinica.agenda_clinica_api.dto;

public record AuthResponse(String token, PatientDTO patient) {
}
