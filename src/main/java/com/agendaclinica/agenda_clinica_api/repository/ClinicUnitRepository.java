package com.agendaclinica.agenda_clinica_api.repository;

import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClinicUnitRepository extends JpaRepository<ClinicUnit, Long> {
    Optional<ClinicUnit> findByName(String name);
}
