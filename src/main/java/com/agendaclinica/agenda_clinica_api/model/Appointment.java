package com.agendaclinica.agenda_clinica_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter @Setter @NoArgsConstructor
public class Appointment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Patient patient;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Doctor doctor;

    /** Horário reservado. Fica nulo quando a consulta é cancelada (o horário volta a ficar livre). */
    @ManyToOne(fetch = FetchType.LAZY)
    private TimeSlot slot;

    @ManyToOne(optional = false)
    private HealthInsurance healthInsurance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    // Data e hora ficam copiadas aqui para o histórico não depender do slot.
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    public boolean hasPassed(LocalDateTime now) {
        return LocalDateTime.of(appointmentDate, appointmentTime).isBefore(now);
    }

    /** Consulta ativa cuja data já passou é tratada como concluída, sem precisar de job agendado. */
    public AppointmentStatus statusAt(LocalDateTime now) {
        if (status.isActive() && hasPassed(now)) return AppointmentStatus.COMPLETED;
        return status;
    }
}
