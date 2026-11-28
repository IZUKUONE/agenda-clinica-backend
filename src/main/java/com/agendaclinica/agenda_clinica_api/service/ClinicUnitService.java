package com.agendaclinica.agenda_clinica_api.service;

import com.agendaclinica.agenda_clinica_api.dto.ClinicUnitDTO;
import com.agendaclinica.agenda_clinica_api.repository.ClinicUnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicUnitService {

    private final ClinicUnitRepository repository;

    @Transactional(readOnly = true)
    public List<ClinicUnitDTO> findAll() {
        return repository.findAll().stream().map(ClinicUnitDTO::from).toList();
    }
}