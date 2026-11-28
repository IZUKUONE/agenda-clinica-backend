package com.agendaclinica.agenda_clinica_api.repository;


import com.agendaclinica.agenda_clinica_api.model.HealthInsurance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HealthInsuranceRepository extends JpaRepository<HealthInsurance, Long> {
    List<HealthInsurance> findAllByOrderByNameAsc();
}
