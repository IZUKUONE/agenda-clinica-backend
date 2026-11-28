package com.agendaclinica.agenda_clinica_api.config;

import com.agendaclinica.agenda_clinica_api.model.*;
import com.agendaclinica.agenda_clinica_api.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dados de demonstração iguais ao design: a paciente Marlene, duas consultas futuras
 * (Cardiologia presencial e Clínica Geral por teleconsulta) e duas anteriores (concluída e cancelada).
 * Roda uma única vez (só se ainda não houver paciente) e SOMENTE com app.seed.demo-patient=true
 * (desligado por padrão: em produção não cria paciente fictícia).
 */
@Configuration
public class AppointmentDataLoader {

    @Bean
    @Order(3)
    CommandLineRunner seedAppointments(PatientRepository patients, AppointmentRepository appointments,
                                       DoctorRepository doctors, ClinicUnitRepository units,
                                       SpecialtyRepository specialties, HealthInsuranceRepository insurances,
                                       TimeSlotRepository slots,
                                       @Value("${app.seed.demo-patient:false}") boolean enabled) {
        return args -> {
            if (!enabled || patients.count() > 0) return;

            Patient marlene = new Patient();
            marlene.setName("Marlene da Silva");
            marlene = patients.save(marlene);

            Map<String, Doctor> byCrm = doctors.findAll().stream()
                    .collect(Collectors.toMap(Doctor::getCrm, d -> d));
            Map<String, HealthInsurance> ins = insurances.findAll().stream()
                    .collect(Collectors.toMap(HealthInsurance::getName, i -> i));
            Map<String, Specialty> spec = specialties.findAll().stream()
                    .collect(Collectors.toMap(Specialty::getName, s -> s));
            Map<String, ClinicUnit> unitByName = units.findAll().stream()
                    .collect(Collectors.toMap(ClinicUnit::getName, u -> u));

            // Profissionais que só aparecem no histórico (sem agenda aberta, por isso não entram na busca).
            Doctor marina = doctors.save(historicDoctor("Dra. Marina Souza", "CRM-SP 131.274",
                    spec.get("Oftalmologia"), unitByName.get("Clínica Vida"), ins.get("Unimed")));
            Doctor pedro = doctors.save(historicDoctor("Dr. Pedro Almeida", "CRM-SP 149.350",
                    spec.get("Dermatologia"), unitByName.get("Centro Médico Paulista"), ins.get("Unimed")));

            LocalDate today = LocalDate.now();

            // Futuras: reservam um horário real da agenda.
            book(appointments, slots, marlene, byCrm.get("CRM-SP 145.892"), nextWeekday(today.plusDays(3)),
                    "09:00", AppointmentType.IN_PERSON, ins.get("Unimed"), AppointmentStatus.CONFIRMED);
            book(appointments, slots, marlene, byCrm.get("CRM-SP 152.608"), nextWeekday(today.plusDays(12)),
                    "14:00", AppointmentType.TELEHEALTH, ins.get("Amil"), AppointmentStatus.SCHEDULED);

            // Anteriores: só histórico.
            history(appointments, marlene, marina, today.minusDays(4), "10:30",
                    AppointmentType.IN_PERSON, ins.get("Unimed"), AppointmentStatus.COMPLETED);
            history(appointments, marlene, pedro, today.minusDays(8), "15:00",
                    AppointmentType.IN_PERSON, ins.get("Unimed"), AppointmentStatus.CANCELLED);
        };
    }

    private static void book(AppointmentRepository appointments, TimeSlotRepository slots, Patient patient,
                             Doctor doctor, LocalDate from, String time, AppointmentType type,
                             HealthInsurance insurance, AppointmentStatus status) {
        if (doctor == null) return;
        slots.findFirstByDoctorIdAndSlotDateGreaterThanEqualAndSlotTimeAndBookedFalseOrderBySlotDateAsc(
                        doctor.getId(), from, LocalTime.parse(time))
                .ifPresent(slot -> {
                    slot.setBooked(true);
                    slots.save(slot);
                    Appointment a = base(patient, doctor, slot.getSlotDate(), slot.getSlotTime(), type, insurance, status);
                    a.setSlot(slot);
                    appointments.save(a);
                });
    }

    private static void history(AppointmentRepository appointments, Patient patient, Doctor doctor,
                                LocalDate date, String time, AppointmentType type,
                                HealthInsurance insurance, AppointmentStatus status) {
        appointments.save(base(patient, doctor, date, LocalTime.parse(time), type, insurance, status));
    }

    private static Appointment base(Patient patient, Doctor doctor, LocalDate date, LocalTime time,
                                    AppointmentType type, HealthInsurance insurance, AppointmentStatus status) {
        Appointment a = new Appointment();
        a.setPatient(patient);
        a.setDoctor(doctor);
        a.setAppointmentDate(date);
        a.setAppointmentTime(time);
        a.setType(type);
        a.setHealthInsurance(insurance);
        a.setStatus(status);
        return a;
    }

    private static Doctor historicDoctor(String name, String crm, Specialty specialty, ClinicUnit unit,
                                         HealthInsurance insurance) {
        Doctor d = new Doctor();
        d.setName(name);
        d.setCrm(crm);
        d.setSpecialty(specialty);
        d.setClinicUnit(unit);
        d.setInPerson(true);
        d.getHealthInsurances().add(insurance);
        return d;
    }

    private static LocalDate nextWeekday(LocalDate d) {
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) d = d.plusDays(1);
        return d;
    }
}
