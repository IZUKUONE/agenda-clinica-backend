package com.agendaclinica.agenda_clinica_api.controller;
import com.agendaclinica.agenda_clinica_api.dto.SpecialtyDTO;
import com.agendaclinica.agenda_clinica_api.service.SpecialtyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
@RequiredArgsConstructor
public class SpecialtyController {

    private final SpecialtyService service;

    @GetMapping
    public List<SpecialtyDTO> findAll() {
        return service.findAll();
    }
}
