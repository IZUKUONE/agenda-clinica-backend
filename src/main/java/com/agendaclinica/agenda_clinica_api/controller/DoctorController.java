package com.agendaclinica.agenda_clinica_api.controller;

import com.agendaclinica.agenda_clinica_api.dto.DoctorAvailabilityDTO;
import com.agendaclinica.agenda_clinica_api.dto.DoctorDTO;
import com.agendaclinica.agenda_clinica_api.dto.TimeSlotDTO;
import com.agendaclinica.agenda_clinica_api.model.AppointmentType;
import com.agendaclinica.agenda_clinica_api.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService service;

    @GetMapping("/available")
    public List<DoctorAvailabilityDTO> available(
            @RequestParam(name = "type", defaultValue = "IN_PERSON") AppointmentType type,
            @RequestParam(name = "specialty", required = false) String specialty,
            @RequestParam(name = "healthInsurance", required = false) String healthInsurance,
            @RequestParam(name = "unit", required = false) String unit,
            @RequestParam(name = "neighborhood", required = false) String neighborhood,
            @RequestParam(name = "city", required = false) String city) {
        return service.searchAvailable(type, specialty, healthInsurance, unit, neighborhood, city);
    }

    @GetMapping("/{id}")
    public DoctorDTO findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/slots")
    public List<TimeSlotDTO> slots(
            @PathVariable("id") Long id,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.findSlots(id, date);
    }

    @GetMapping("/{id}/available-dates")
    public List<LocalDate> availableDates(
            @PathVariable("id") Long id,
            @RequestParam(name = "limit", defaultValue = "3") int limit) {
        return service.findAvailableDates(id, limit);
    }
}
