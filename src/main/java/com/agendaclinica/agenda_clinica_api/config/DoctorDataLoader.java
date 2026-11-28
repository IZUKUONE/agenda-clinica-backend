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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class DoctorDataLoader {

    @Bean
    @Order(2)
    CommandLineRunner seedDoctors(ClinicUnitRepository units, DoctorRepository doctors,
                                  TimeSlotRepository slots, HealthInsuranceRepository insurances,
                                  SpecialtyRepository specialties,
                                  @Value("${app.seed.demo-catalog:true}") boolean enabled) {
        return args -> {
            // Médicos e unidades de demonstração. Desligue com app.seed.demo-catalog=false quando tiver dados reais.
            if (!enabled || doctors.count() > 0) return;

            Map<String, HealthInsurance> ins = insurances.findAll().stream()
                    .collect(Collectors.toMap(HealthInsurance::getName, i -> i));
            Map<String, Specialty> spec = specialties.findAll().stream()
                    .collect(Collectors.toMap(Specialty::getName, s -> s));

            ClinicUnit vida = units.save(unit("Clínica Vida", "Vila Mariana", "São Paulo", "Rua Domingos de Morais, 1.200"));
            ClinicUnit paulista = units.save(unit("Centro Médico Paulista", "Bela Vista", "São Paulo", "Av. Paulista, 900"));
            ClinicUnit bemEstar = units.save(unit("Clínica Bem-Estar", "Centro", "São Paulo", "Rua Sete de Abril, 240"));

            Doctor ana = doctors.save(doctor("Dra. Ana Beatriz Costa", "CRM-SP 145.892", spec.get("Cardiologia"),
                    vida, true, false, ins.get("Unimed"), ins.get("Amil"), ins.get("Bradesco Saúde")));
            Doctor rafael = doctors.save(doctor("Dr. Rafael Oliveira", "CRM-SP 178.436", spec.get("Neurologia"),
                    paulista, true, false, ins.get("Unimed"), ins.get("SulAmérica")));
            Doctor helena = doctors.save(doctor("Dra. Helena Martins", "CRM-SP 162.705", spec.get("Clínica Geral"),
                    bemEstar, true, false, ins.get("Amil"), ins.get("Bradesco Saúde"), ins.get("SulAmérica")));
            Doctor paulo = doctors.save(doctor("Dr. Paulo Mendes", "CRM-SP 152.608", spec.get("Clínica Geral"),
                    null, false, true, ins.get("Amil")));

            createSlots(slots, ana, 3, "09:00", "10:30", "14:00", "15:30");
            createSlots(slots, rafael, 4, "08:30", "11:00", "15:30");
            createSlots(slots, helena, 5, "09:30", "13:00", "16:00");
            createSlots(slots, paulo, 4, "14:00", "16:00");
        };
    }

    private static ClinicUnit unit(String name, String neighborhood, String city, String address) {
        ClinicUnit u = new ClinicUnit();
        u.setName(name);
        u.setNeighborhood(neighborhood);
        u.setCity(city);
        u.setAddress(address);
        return u;
    }

    private static Doctor doctor(String name, String crm, Specialty specialty, ClinicUnit unit,
                                 boolean inPerson, boolean telehealth, HealthInsurance... insurances) {
        Doctor d = new Doctor();
        d.setName(name);
        d.setCrm(crm);
        d.setSpecialty(specialty);
        d.setClinicUnit(unit);
        d.setInPerson(inPerson);
        d.setTelehealth(telehealth);
        d.getHealthInsurances().addAll(List.of(insurances));
        return d;
    }

    private static void createSlots(TimeSlotRepository repo, Doctor doctor, int startOffset, String... hours) {
        List<TimeSlot> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = startOffset; i < startOffset + 30; i++) {
            LocalDate date = today.plusDays(i);
            if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) continue;
            for (String h : hours) list.add(new TimeSlot(doctor, date, LocalTime.parse(h)));
        }
        repo.saveAll(list);
    }
}

