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
import java.util.List;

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
            List<LocalTime> times = slots.findDistinctSlotTimes(doctor.getId());
            LocalDate from = last.isBefore(today) ? today.plusDays(1) : last.plusDays(1);
            List<TimeSlot> novos = new ArrayList<>();
            for (LocalDate d = from; !d.isAfter(horizon); d = d.plusDays(1)) {
                if (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) continue;
                for (LocalTime t : times) novos.add(new TimeSlot(doctor, d, t));
            }
            if (!novos.isEmpty()) {
                slots.saveAll(novos);
                created += novos.size();
            }
        }
        if (created > 0) log.info("Agenda renovada: {} novos horários até {}", created, horizon);
    }
}
