package com.agendaclinica.agenda_clinica_api.controller;
import com.agendaclinica.agenda_clinica_api.dto.HealthInsuranceDTO;
import com.agendaclinica.agenda_clinica_api.service.HealthInsuranceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/health-insurances")
@RequiredArgsConstructor
public class HealthInsuranceController {

    private final HealthInsuranceService service;

    @GetMapping
    public List<HealthInsuranceDTO> findAll() {
        return service.findAll();
    }
}
