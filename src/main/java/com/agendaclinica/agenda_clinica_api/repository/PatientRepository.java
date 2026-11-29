package com.agendaclinica.agenda_clinica_api.repository;

import com.agendaclinica.agenda_clinica_api.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByEmailHash(String emailHash);
    Optional<Patient> findBySessionToken(String sessionToken);
    boolean existsByEmailHash(String emailHash);
    boolean existsByCpfHash(String cpfHash);
}
