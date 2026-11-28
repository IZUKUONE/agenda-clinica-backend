package com.agendaclinica.agenda_clinica_api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record RescheduleRequest(
        @NotNull(message = "Informe a nova data.") LocalDate date,
        @NotNull(message = "Informe o novo horário.") LocalTime time) {
}
