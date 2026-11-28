package com.agendaclinica.agenda_clinica_api.service;

import com.agendaclinica.agenda_clinica_api.dto.AppointmentDTO;
import com.agendaclinica.agenda_clinica_api.dto.CreateAppointmentRequest;
import com.agendaclinica.agenda_clinica_api.dto.RescheduleRequest;
import com.agendaclinica.agenda_clinica_api.model.*;
import com.agendaclinica.agenda_clinica_api.repository.AppointmentRepository;
import com.agendaclinica.agenda_clinica_api.repository.DoctorRepository;
import com.agendaclinica.agenda_clinica_api.repository.PatientRepository;
import com.agendaclinica.agenda_clinica_api.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    static final String SLOT_TAKEN = "Esse horário acabou de ser ocupado. Escolha outro horário.";

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository slotRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public List<AppointmentDTO> findAll(Long patientId) {
        LocalDateTime now = LocalDateTime.now();
        return appointmentRepository
                .findByPatientIdOrderByAppointmentDateAscAppointmentTimeAsc(patientId)
                .stream().map(a -> AppointmentDTO.from(a, now)).toList();
    }

    @Transactional
    public AppointmentDTO create(Long patientId, CreateAppointmentRequest req) {
        Patient patient = patientRepository.getReferenceById(patientId);
        Doctor doctor = doctorRepository.findById(req.doctorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado."));

        boolean telehealth = req.type() == AppointmentType.TELEHEALTH;
        if (telehealth ? !doctor.isTelehealth() : !doctor.isInPerson()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    telehealth ? "Este profissional não atende por teleconsulta."
                               : "Este profissional não atende presencialmente.");
        }

        HealthInsurance insurance = doctor.getHealthInsurances().stream()
                .filter(i -> i.getName().equals(req.healthInsurance()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Este profissional não atende pelo convênio informado."));

        TimeSlot slot = slotRepository
                .findByDoctorIdAndSlotDateAndSlotTime(doctor.getId(), req.date(), req.time())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, SLOT_TAKEN));
        reserve(slot);

        Appointment a = new Appointment();
        a.setPatient(patient);
        a.setDoctor(doctor);
        a.setSlot(slot);
        a.setHealthInsurance(insurance);
        a.setType(req.type());
        a.setStatus(telehealth ? AppointmentStatus.SCHEDULED : AppointmentStatus.CONFIRMED);
        a.setAppointmentDate(slot.getSlotDate());
        a.setAppointmentTime(slot.getSlotTime());
        return AppointmentDTO.from(appointmentRepository.save(a), LocalDateTime.now());
    }

    /**
     * Remarcar numa única transação: o novo horário é reservado primeiro; se estiver ocupado,
     * nada muda e a consulta atual é mantida. Só depois o horário antigo é liberado.
     */
    @Transactional
    public AppointmentDTO reschedule(Long patientId, Long id, RescheduleRequest req) {
        Appointment a = findOwned(patientId, id);
        requireActive(a);

        TimeSlot target = slotRepository
                .findByDoctorIdAndSlotDateAndSlotTime(a.getDoctor().getId(), req.date(), req.time())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, SLOT_TAKEN));

        TimeSlot old = a.getSlot();
        if (old != null && old.getId().equals(target.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escolha um horário diferente do atual.");
        }

        reserve(target);
        if (old != null) {
            old.setBooked(false);
            slotRepository.save(old);
        }
        a.setSlot(target);
        a.setAppointmentDate(target.getSlotDate());
        a.setAppointmentTime(target.getSlotTime());
        return AppointmentDTO.from(appointmentRepository.save(a), LocalDateTime.now());
    }

    @Transactional
    public AppointmentDTO cancel(Long patientId, Long id) {
        Appointment a = findOwned(patientId, id);
        requireActive(a);

        TimeSlot slot = a.getSlot();
        if (slot != null) {
            slot.setBooked(false);
            slotRepository.save(slot);
        }
        a.setSlot(null);
        a.setStatus(AppointmentStatus.CANCELLED);
        return AppointmentDTO.from(appointmentRepository.save(a), LocalDateTime.now());
    }

    // ---- helpers ----

    private void reserve(TimeSlot slot) {
        if (slot.isBooked()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, SLOT_TAKEN);
        }
        if (!LocalDateTime.of(slot.getSlotDate(), slot.getSlotTime()).isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse horário já passou. Escolha outro horário.");
        }
        slot.setBooked(true);
        // saveAndFlush: se outra pessoa reservou ao mesmo tempo, o @Version falha aqui (vira 409).
        slotRepository.saveAndFlush(slot);
    }

    private void requireActive(Appointment a) {
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta consulta já foi cancelada.");
        }
        if (a.statusAt(LocalDateTime.now()) == AppointmentStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta consulta já foi realizada.");
        }
    }

    private Appointment findOwned(Long patientId, Long id) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (!a.getPatient().getId().equals(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada.");
        }
        return a;
    }
}
