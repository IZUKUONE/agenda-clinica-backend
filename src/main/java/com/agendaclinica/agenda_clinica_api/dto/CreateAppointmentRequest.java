package com.agendaclinica.agenda_clinica_api.dto;

import com.agendaclinica.agenda_clinica_api.model.AppointmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateAppointmentRequest(
        @NotNull(message = "Informe o profissional.") Long doctorId,
        @NotNull(message = "Informe a data da consulta.") LocalDate date,
        @NotNull(message = "Informe o horário da consulta.") LocalTime time,
        @NotNull(message = "Informe o tipo de atendimento.") AppointmentType type,
        @NotBlank(message = "Informe o convênio.") String healthInsurance) {
}
