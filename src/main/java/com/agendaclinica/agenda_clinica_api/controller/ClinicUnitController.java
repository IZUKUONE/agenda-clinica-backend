package com.agendaclinica.agenda_clinica_api.controller;

import com.agendaclinica.agenda_clinica_api.dto.ClinicUnitDTO;
import com.agendaclinica.agenda_clinica_api.service.ClinicUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clinic-units")
@RequiredArgsConstructor
public class ClinicUnitController {

    private final ClinicUnitService service;

    @GetMapping
    public List<ClinicUnitDTO> findAll() {
        return service.findAll();
    }
}
