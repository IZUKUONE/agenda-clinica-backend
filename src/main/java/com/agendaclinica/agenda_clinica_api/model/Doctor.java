package com.agendaclinica.agenda_clinica_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter @Setter @NoArgsConstructor
public class Doctor {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String crm;

    @ManyToOne(optional = false)
    private Specialty specialty;

    @ManyToOne
    private ClinicUnit clinicUnit;

    @ManyToMany
    @JoinTable(name = "doctor_health_insurance",
            joinColumns = @JoinColumn(name = "doctor_id"),
            inverseJoinColumns = @JoinColumn(name = "health_insurance_id"))
    private Set<HealthInsurance> healthInsurances = new HashSet<>();

    private boolean inPerson;
    private boolean telehealth;
}