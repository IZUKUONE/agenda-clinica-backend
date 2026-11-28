package com.agendaclinica.agenda_clinica_api.service;

import com.agendaclinica.agenda_clinica_api.dto.SpecialtyDTO;
import com.agendaclinica.agenda_clinica_api.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecialtyService {

    private final SpecialtyRepository repository;

    @Transactional(readOnly = true)
    public List<SpecialtyDTO> findAll() {
        return repository.findAllByOrderByNameAsc().stream()
                .map(SpecialtyDTO::from)
                .toList();
    }
}
