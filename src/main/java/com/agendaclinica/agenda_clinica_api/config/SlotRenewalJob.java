package com.agendaclinica.agenda_clinica_api.config;

import com.agendaclinica.agenda_clinica_api.model.Doctor;
import com.agendaclinica.agenda_clinica_api.model.TimeSlot;
import com.agendaclinica.agenda_clinica_api.repository.DoctorRepository;
import com.agendaclinica.agenda_clinica_api.repository.TimeSlotRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Slf4j
@Component
public class SlotRenewalJob {

    private final DoctorRepository doctors;
    private final TimeSlotRepository slots;
    private final TransactionTemplate tx;

    @Value("${app.slots.auto-renew:true}")
    private boolean autoRenew = true;

    @Value("${app.slots.horizon-days:30}")
    private int horizonDays = 30;

    public SlotRenewalJob(DoctorRepository doctors, TimeSlotRepository slots, PlatformTransactionManager tm) {
        this.doctors = doctors;
        this.slots = slots;
        this.tx = new TransactionTemplate(tm);
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 30 3 * * *")
    public void renew() {
        if (!autoRenew) return;
        try {
            tx.executeWithoutResult(status -> extend());
        } catch (RuntimeException e) {
            log.error("Falha ao renovar a agenda de horários", e);
        }
    }

    private void extend() {
        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(horizonDays);
        int created = 0;
        for (Doctor doctor : doctors.findAll()) {
            LocalDate last = slots.findLastSlotDate(doctor.getId());
            if (last == null) continue;
            Map<DayOfWeek, Set<LocalTime>> week = weeklyPattern(doctor.getId(), last);
            LocalDate from = last.isBefore(today) ? today.plusDays(1) : last.plusDays(1);
            List<TimeSlot> novos = new ArrayList<>();
            for (LocalDate d = from; !d.isAfter(horizon); d = d.plusDays(1)) {
                for (LocalTime t : week.getOrDefault(d.getDayOfWeek(), Collections.<LocalTime>emptySet())) {
                    novos.add(new TimeSlot(doctor, d, t));
                }
            }
            if (!novos.isEmpty()) {
                slots.saveAll(novos);
                created += novos.size();
            }
        }
        if (created > 0) log.info("Agenda renovada: {} novos horários até {}", created, horizon);
    }

    private Map<DayOfWeek, Set<LocalTime>> weeklyPattern(Long doctorId, LocalDate last) {
        Map<DayOfWeek, Set<LocalTime>> week = new EnumMap<>(DayOfWeek.class);
        for (TimeSlot s : slots.findByDoctorIdAndSlotDateBetween(doctorId, last.minusDays(13), last)) {
            week.computeIfAbsent(s.getSlotDate().getDayOfWeek(), k -> new TreeSet<>()).add(s.getSlotTime());
        }
        return week;
    }
}
