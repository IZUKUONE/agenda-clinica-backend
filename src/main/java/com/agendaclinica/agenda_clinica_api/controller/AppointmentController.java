package com.agendaclinica.agenda_clinica_api.controller;

import com.agendaclinica.agenda_clinica_api.dto.AppointmentDTO;
import com.agendaclinica.agenda_clinica_api.dto.CreateAppointmentRequest;
import com.agendaclinica.agenda_clinica_api.dto.RescheduleRequest;
import com.agendaclinica.agenda_clinica_api.service.AppointmentService;
import com.agendaclinica.agenda_clinica_api.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Todas as rotas exigem "Authorization: Bearer <token>" e só enxergam as consultas do próprio paciente. */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService service;
    private final PatientService patients;

    @GetMapping
    public List<AppointmentDTO> findAll(@RequestHeader(name = "Authorization", required = false) String auth) {
        return service.findAll(patients.requirePatientId(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDTO create(@RequestHeader(name = "Authorization", required = false) String auth,
                                 @Valid @RequestBody CreateAppointmentRequest request) {
        return service.create(patients.requirePatientId(auth), request);
    }

    @PatchMapping("/{id}/reschedule")
    public AppointmentDTO reschedule(@RequestHeader(name = "Authorization", required = false) String auth,
                                     @PathVariable("id") Long id,
                                     @Valid @RequestBody RescheduleRequest request) {
        return service.reschedule(patients.requirePatientId(auth), id, request);
    }

    @PatchMapping("/{id}/cancel")
    public AppointmentDTO cancel(@RequestHeader(name = "Authorization", required = false) String auth,
                                 @PathVariable("id") Long id) {
        return service.cancel(patients.requirePatientId(auth), id);
    }
}
