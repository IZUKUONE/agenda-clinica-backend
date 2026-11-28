package com.agendaclinica.agenda_clinica_api.dto;
import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;
import com.agendaclinica.agenda_clinica_api.model.Doctor;
import com.agendaclinica.agenda_clinica_api.model.HealthInsurance;
import com.agendaclinica.agenda_clinica_api.model.TimeSlot;

import java.time.LocalDate;
import java.util.List;

public record DoctorAvailabilityDTO(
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
        boolean telehealth,
        LocalDate nextDate,
        List<TimeSlotDTO> nextSlots) {

    public static DoctorAvailabilityDTO from(Doctor d, LocalDate nextDate, List<TimeSlot> slots) {
        ClinicUnit u = d.getClinicUnit();
        return new DoctorAvailabilityDTO(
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
                d.isTelehealth(),
                nextDate,
                slots.stream().map(TimeSlotDTO::from).toList());
    }
}
