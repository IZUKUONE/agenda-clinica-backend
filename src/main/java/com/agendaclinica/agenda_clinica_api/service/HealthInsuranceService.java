package com.agendaclinica.agenda_clinica_api.service;

import com.agendaclinica.agenda_clinica_api.dto.HealthInsuranceDTO;
import com.agendaclinica.agenda_clinica_api.repository.HealthInsuranceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HealthInsuranceService {

    private final HealthInsuranceRepository repository;

    @Transactional(readOnly = true)
    public List<HealthInsuranceDTO> findAll() {
        return repository.findAllByOrderByNameAsc().stream()
                .map(HealthInsuranceDTO::from)
                .toList();
    }
}
