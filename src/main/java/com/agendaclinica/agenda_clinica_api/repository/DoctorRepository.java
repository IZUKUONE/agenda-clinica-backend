package com.agendaclinica.agenda_clinica_api.repository;

import com.agendaclinica.agenda_clinica_api.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DoctorRepository extends JpaRepository<Doctor, Long>, JpaSpecificationExecutor<Doctor> {
    boolean existsByCrm(String crm);
}
