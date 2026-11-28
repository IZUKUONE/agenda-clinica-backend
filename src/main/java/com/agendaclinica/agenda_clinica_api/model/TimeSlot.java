package com.agendaclinica.agenda_clinica_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "time_slot",
        uniqueConstraints = @UniqueConstraint(columnNames = {"doctor_id", "slot_date", "slot_time"}))
@Getter @Setter @NoArgsConstructor
public class TimeSlot {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Doctor doctor;

    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    @Column(name = "slot_time", nullable = false)
    private LocalTime slotTime;

    private boolean booked;

    @Version
    private Long version;

    public TimeSlot(Doctor doctor, LocalDate slotDate, LocalTime slotTime) {
        this.doctor = doctor;
        this.slotDate = slotDate;
        this.slotTime = slotTime;
    }
}
