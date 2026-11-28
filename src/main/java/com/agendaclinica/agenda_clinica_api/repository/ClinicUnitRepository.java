package com.agendaclinica.agenda_clinica_api.repository;

import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicUnitRepository extends JpaRepository<ClinicUnit, Long> {
}