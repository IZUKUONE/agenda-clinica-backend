package com.agendaclinica.agenda_clinica_api.config;

import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;
import com.agendaclinica.agenda_clinica_api.model.Doctor;
import com.agendaclinica.agenda_clinica_api.model.HealthInsurance;
import com.agendaclinica.agenda_clinica_api.model.Specialty;
import com.agendaclinica.agenda_clinica_api.model.TimeSlot;
import com.agendaclinica.agenda_clinica_api.repository.ClinicUnitRepository;
import com.agendaclinica.agenda_clinica_api.repository.DoctorRepository;
import com.agendaclinica.agenda_clinica_api.repository.HealthInsuranceRepository;
import com.agendaclinica.agenda_clinica_api.repository.SpecialtyRepository;
import com.agendaclinica.agenda_clinica_api.repository.TimeSlotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Configuration
public class DoctorDataLoader {

    private enum Fill { NONE, SPRINKLED, FIRST_WEEK_FULL }

    private record UnitSeed(String name, String legacyName, String neighborhood, String address) {}

    private record Seed(String name, String crm, String specialty, String unit, boolean inPerson, boolean telehealth,
                        List<String> insurances, Map<DayOfWeek, List<String>> week, int startOffset, Fill fill) {}

    private static final Set<DayOfWeek> WEEKDAYS = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
    private static final Set<DayOfWeek> TUE_THU = EnumSet.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY);
    private static final Set<DayOfWeek> SATURDAY = EnumSet.of(DayOfWeek.SATURDAY);

    private static final List<String> ALL = List.of("Unimed", "Amil", "Bradesco Saúde", "SulAmérica");

    private static final String CITY = "Petrolina";

    private static final List<UnitSeed> UNITS = List.of(
            new UnitSeed("Clínica Vida", "Clínica Vida", "Centro", "Rua das Cajazeiras, 120"),
            new UnitSeed("Centro Médico do Vale", "Centro Médico Paulista", "Jardim Petrópolis", "Rua dos Umbuzeiros, 900"),
            new UnitSeed("Clínica Bem-Estar", "Clínica Bem-Estar", "São Gonçalo", "Rua do Mandacaru, 240"),
            new UnitSeed("Clínica Sertão Saúde", "Clínica Pinheiros Saúde", "João de Deus", "Rua das Oiticicas, 850"),
            new UnitSeed("Clínica São Francisco", "Clínica Moema Médica", "Maria Auxiliadora", "Av. dos Juazeiros, 2.120"),
            new UnitSeed("Centro de Diagnóstico Petrolina", "Centro de Diagnóstico Tatuapé", "Jatobá", "Rua do Xique-Xique, 1.050"),
            new UnitSeed("Clínica Velho Chico", "Clínica Jardins", "Antônio Cassimiro", "Av. Beira Rio, 1.300"));

    private static final List<Seed> SEEDS = List.of(
            new Seed("Dra. Ana Beatriz Costa", "CRM-PE 145.892", "Cardiologia", "Clínica Vida", true, false,
                    List.of("Unimed", "Amil", "Bradesco Saúde"), weekdays("09:00", "10:30", "14:00", "15:30"), 3, Fill.NONE),
            new Seed("Dr. Rafael Oliveira", "CRM-PE 178.436", "Neurologia", "Centro Médico do Vale", true, false,
                    List.of("Unimed", "SulAmérica"), weekdays("08:30", "11:00", "15:30"), 4, Fill.NONE),
            new Seed("Dra. Helena Martins", "CRM-PE 162.705", "Clínica Geral", "Clínica Bem-Estar", true, false,
                    List.of("Amil", "Bradesco Saúde", "SulAmérica"), weekdays("09:30", "13:00", "16:00"), 5, Fill.NONE),
            new Seed("Dr. Paulo Mendes", "CRM-PE 152.608", "Clínica Geral", null, false, true,
                    List.of("Amil"), weekdays("14:00", "16:00"), 4, Fill.NONE),

            new Seed("Dr. Marcelo Tavares Lima", "CRM-PE 120.347", "Cardiologia", "Clínica São Francisco", true, false,
                    List.of("Unimed", "SulAmérica"), weekdays("13:30", "15:00", "16:30", "18:00"), 2, Fill.SPRINKLED),
            new Seed("Dra. Juliana Prado", "CRM-PE 133.892", "Neurologia", "Clínica Sertão Saúde", true, false,
                    List.of("Amil", "Bradesco Saúde"), on(TUE_THU, "08:00", "09:30", "11:00"), 3, Fill.NONE),
            new Seed("Dr. André Nogueira", "CRM-PE 141.226", "Hematologia", "Centro Médico do Vale", true, false,
                    ALL, weekdays("08:00", "09:00", "10:00", "11:00", "14:00", "15:00", "16:00"), 1, Fill.SPRINKLED),
            new Seed("Dra. Luciana Ferraz", "CRM-PE 127.508", "Pneumologia", "Centro de Diagnóstico Petrolina", true, false,
                    List.of("Unimed", "Bradesco Saúde"), weekdays("08:30", "09:30", "10:30"), 2, Fill.NONE),
            new Seed("Dr. Henrique Salles", "CRM-PE 156.774", "Pneumologia", null, false, true,
                    List.of("Amil", "SulAmérica"), weekdays("18:30", "19:30", "20:30"), 1, Fill.NONE),
            new Seed("Dr. Gustavo Ribeiro", "CRM-PE 138.619", "Ortopedia", "Clínica Velho Chico", true, false,
                    List.of("Unimed", "Amil", "SulAmérica"), weekdays("08:00", "09:30", "11:00", "14:00", "15:30", "17:00"), 1, Fill.FIRST_WEEK_FULL),
            new Seed("Dra. Patrícia Moura", "CRM-PE 164.031", "Ortopedia", "Clínica Vida", true, false,
                    List.of("Bradesco Saúde", "SulAmérica"), on(SATURDAY, "09:00", "10:00", "11:00"), 2, Fill.NONE),
            new Seed("Dra. Beatriz Campos", "CRM-PE 149.883", "Endocrinologia", "Clínica Bem-Estar", true, false,
                    ALL, weekdays("14:00", "16:30"), 3, Fill.SPRINKLED),
            new Seed("Dr. Thiago Bastos", "CRM-PE 171.246", "Endocrinologia", "Clínica Sertão Saúde", true, true,
                    List.of("Unimed"), weekdays("08:30", "10:00", "11:30"), 2, Fill.NONE),
            new Seed("Dr. Eduardo Fontes", "CRM-PE 125.730", "Oftalmologia", "Clínica São Francisco", true, false,
                    List.of("Amil", "Bradesco Saúde", "SulAmérica"), weekdays("13:00", "14:30", "16:00"), 2, Fill.NONE),
            new Seed("Dra. Renata Siqueira", "CRM-PE 159.402", "Oftalmologia", "Centro Médico do Vale", true, false,
                    List.of("Unimed"), weekdays("09:00", "10:30"), 14, Fill.NONE),
            new Seed("Dra. Carolina Esteves", "CRO-PE 98.214", "Odontologia", "Clínica Velho Chico", true, false,
                    List.of("Amil", "SulAmérica"), weekdays("08:00", "09:00", "10:00", "11:00", "14:00", "15:00", "16:00", "17:00"), 1, Fill.SPRINKLED),
            new Seed("Dr. Felipe Aragão", "CRO-PE 102.377", "Odontologia", "Clínica Sertão Saúde", true, false,
                    List.of("Unimed", "Bradesco Saúde"), weekdays("18:00", "19:00", "20:00"), 2, Fill.NONE),
            new Seed("Dra. Mariana Teixeira", "CRM-PE 135.581", "Pediatria", "Clínica Vida", true, false,
                    ALL, weekdays("08:30", "09:30", "10:30", "14:00", "15:00", "16:00"), 1, Fill.SPRINKLED),
            new Seed("Dr. Lucas Almeida Prado", "CRM-PE 167.908", "Pediatria", null, false, true,
                    List.of("Unimed"), weekdays("14:00", "15:00", "16:00"), 2, Fill.NONE),
            new Seed("Dr. Ricardo Menezes", "CRM-PE 122.145", "Gastroenterologia", "Centro de Diagnóstico Petrolina", true, false,
                    List.of("Unimed", "Bradesco Saúde", "SulAmérica"), on(TUE_THU, "08:00", "09:00", "10:00", "14:00", "15:00"), 3, Fill.NONE),
            new Seed("Dra. Fernanda Lacerda", "CRM-PE 152.870", "Gastroenterologia", "Clínica São Francisco", true, false,
                    List.of("Amil"), weekdays("11:00"), 4, Fill.NONE),
            new Seed("Dr. Bruno Carvalho", "CRM-PE 130.452", "Clínica Geral", "Clínica Sertão Saúde", true, false,
                    ALL, weekdays("08:00", "09:00", "10:00", "11:00", "13:30", "14:30", "15:30", "16:30", "18:00", "19:00"), 1, Fill.SPRINKLED),
            new Seed("Dra. Aline Rocha", "CRM-PE 160.317", "Clínica Geral", "Centro de Diagnóstico Petrolina", true, false,
                    List.of("Unimed", "Amil"), both(weekdays("18:00", "19:00"), on(SATURDAY, "09:00", "10:30", "12:00")), 2, Fill.NONE),
            new Seed("Dra. Camila Duarte", "CRM-PE 170.115", "Dermatologia", "Clínica Velho Chico", true, false,
                    ALL, new EnumMap<DayOfWeek, List<String>>(DayOfWeek.class), 1, Fill.NONE));

    @Bean
    @Order(2)
    CommandLineRunner seedDoctors(ClinicUnitRepository units, DoctorRepository doctors, TimeSlotRepository slots,
                                  HealthInsuranceRepository insurances, SpecialtyRepository specialties,
                                  @Value("${app.seed.demo-catalog:true}") boolean enabled,
                                  @Value("${app.slots.horizon-days:30}") int horizonDays) {
        return args -> {
            if (!enabled) return;

            Map<String, HealthInsurance> ins = new HashMap<>();
            for (HealthInsurance i : insurances.findAll()) ins.put(i.getName(), i);
            Map<String, Specialty> spec = new HashMap<>();
            for (Specialty s : specialties.findAll()) spec.put(s.getName(), s);
            Map<String, ClinicUnit> unitByName = new HashMap<>();
            for (ClinicUnit u : units.findAll()) unitByName.put(u.getName(), u);
            for (UnitSeed us : UNITS) {
                ClinicUnit u = unitByName.get(us.name());
                if (u == null && us.legacyName() != null) u = unitByName.remove(us.legacyName());
                if (u == null) u = new ClinicUnit();
                u.setName(us.name());
                u.setNeighborhood(us.neighborhood());
                u.setCity(CITY);
                u.setAddress(us.address());
                unitByName.put(us.name(), units.save(u));
            }

            for (Seed s : SEEDS) {
                Doctor found = doctors.findByCrm(s.crm())
                        .orElseGet(() -> doctors.findByCrm(legacyCrm(s.crm())).orElse(null));
                if (found != null) {
                    if (!s.crm().equals(found.getCrm())) {
                        found.setCrm(s.crm());
                        doctors.save(found);
                    }
                    continue;
                }
                Specialty specialty = spec.get(s.specialty());
                if (specialty == null) continue;
                ClinicUnit unit = s.unit() == null ? null : unitByName.get(s.unit());
                Doctor doctor = doctors.save(doctor(s, specialty, unit, ins));
                slots.saveAll(buildSlots(doctor, s, horizonDays));
            }
        };
    }

    private static String legacyCrm(String crm) {
        return crm.replace("-PE ", "-SP ");
    }

    private static Doctor doctor(Seed s, Specialty specialty, ClinicUnit unit, Map<String, HealthInsurance> ins) {
        Doctor d = new Doctor();
        d.setName(s.name());
        d.setCrm(s.crm());
        d.setSpecialty(specialty);
        d.setClinicUnit(unit);
        d.setInPerson(s.inPerson());
        d.setTelehealth(s.telehealth());
        for (String name : s.insurances()) {
            HealthInsurance h = ins.get(name);
            if (h != null) d.getHealthInsurances().add(h);
        }
        return d;
    }

    private static List<TimeSlot> buildSlots(Doctor doctor, Seed s, int horizonDays) {
        List<TimeSlot> list = new ArrayList<>();
        if (s.week().isEmpty()) return list;
        LocalDate today = LocalDate.now();
        for (int i = s.startOffset(); i < s.startOffset() + horizonDays; i++) {
            LocalDate date = today.plusDays(i);
            List<String> times = s.week().get(date.getDayOfWeek());
            if (times == null) continue;
            for (int idx = 0; idx < times.size(); idx++) {
                TimeSlot slot = new TimeSlot(doctor, date, LocalTime.parse(times.get(idx)));
                slot.setBooked(isBooked(s.fill(), i - s.startOffset(), date, idx));
                list.add(slot);
            }
        }
        return list;
    }

    private static boolean isBooked(Fill fill, int dayIndex, LocalDate date, int slotIndex) {
        return switch (fill) {
            case NONE -> false;
            case FIRST_WEEK_FULL -> dayIndex < 7;
            case SPRINKLED -> (date.getDayOfYear() * 7 + slotIndex * 3) % 5 == 0;
        };
    }

    private static Map<DayOfWeek, List<String>> on(Set<DayOfWeek> days, String... times) {
        Map<DayOfWeek, List<String>> week = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek d : days) week.put(d, List.of(times));
        return week;
    }

    private static Map<DayOfWeek, List<String>> weekdays(String... times) {
        return on(WEEKDAYS, times);
    }

    private static Map<DayOfWeek, List<String>> both(Map<DayOfWeek, List<String>> a, Map<DayOfWeek, List<String>> b) {
        Map<DayOfWeek, List<String>> week = new EnumMap<>(DayOfWeek.class);
        week.putAll(a);
        week.putAll(b);
        return week;
    }
}
