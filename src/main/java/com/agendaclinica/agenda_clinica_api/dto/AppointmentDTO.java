package com.agendaclinica.agenda_clinica_api.dto;

import com.agendaclinica.agenda_clinica_api.model.Appointment;
import com.agendaclinica.agenda_clinica_api.model.AppointmentStatus;
import com.agendaclinica.agenda_clinica_api.model.AppointmentType;
import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;
import com.agendaclinica.agenda_clinica_api.model.Doctor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record AppointmentDTO(
        Long id,
        Long doctorId,
        String doctorName,
        String specialty,
        String crm,
        LocalDate date,
        LocalTime time,
        AppointmentType type,
        String unitName,
        String neighborhood,
        String city,
        String address,
        String healthInsurance,
        AppointmentStatus status) {

    public static AppointmentDTO from(Appointment a, LocalDateTime now) {
        Doctor d = a.getDoctor();
        ClinicUnit u = d.getClinicUnit();
        return new AppointmentDTO(
                a.getId(),
                d.getId(),
                d.getName(),
                d.getSpecialty().getName(),
                d.getCrm(),
                a.getAppointmentDate(),
                a.getAppointmentTime(),
                a.getType(),
                u != null ? u.getName() : null,
                u != null ? u.getNeighborhood() : null,
                u != null ? u.getCity() : null,
                u != null ? u.getAddress() : null,
                a.getHealthInsurance().getName(),
                a.statusAt(now));
    }
}
