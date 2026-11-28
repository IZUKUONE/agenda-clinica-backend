package com.agendaclinica.agenda_clinica_api.repository;

import com.agendaclinica.agenda_clinica_api.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByEmail(String email);
    Optional<Patient> findBySessionToken(String sessionToken);
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
}
