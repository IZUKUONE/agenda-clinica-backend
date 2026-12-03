package com.agendaclinica.agenda_clinica_api.service;

import com.agendaclinica.agenda_clinica_api.dto.DoctorAvailabilityDTO;
import com.agendaclinica.agenda_clinica_api.dto.DoctorDTO;
import com.agendaclinica.agenda_clinica_api.dto.TimeSlotDTO;
import com.agendaclinica.agenda_clinica_api.model.AppointmentType;
import com.agendaclinica.agenda_clinica_api.model.Doctor;
import com.agendaclinica.agenda_clinica_api.model.TimeSlot;
import com.agendaclinica.agenda_clinica_api.repository.DoctorRepository;
import com.agendaclinica.agenda_clinica_api.repository.DoctorSpecs;
import com.agendaclinica.agenda_clinica_api.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final TimeSlotRepository slotRepository;

    @Transactional(readOnly = true)
    public List<DoctorAvailabilityDTO> searchAvailable(AppointmentType type, String specialty,
                                                       String healthInsurance, String unit,
                                                       String neighborhood, String city) {
        LocalDate today = LocalDate.now();
        List<Doctor> doctors = doctorRepository.findAll(DoctorSpecs.search(
                type, blankToNull(specialty), blankToNull(healthInsurance),
                blankToNull(unit), blankToNull(neighborhood), blankToNull(city)));

        List<DoctorAvailabilityDTO> result = new ArrayList<>();
        for (Doctor d : doctors) {
            slotRepository
                    .findFirstByDoctorIdAndBookedFalseAndSlotDateAfterOrderBySlotDateAscSlotTimeAsc(d.getId(), today)
                    .ifPresent(first -> {
                        List<TimeSlot> slots = slotRepository
                                .findByDoctorIdAndSlotDateAndBookedFalseOrderBySlotTimeAsc(d.getId(), first.getSlotDate())
                                .stream().limit(6).toList();
                        result.add(DoctorAvailabilityDTO.from(d, first.getSlotDate(), slots));
                    });
        }
        result.sort(Comparator.comparing(DoctorAvailabilityDTO::nextDate));
        return result;
    }

    @Transactional(readOnly = true)
    public DoctorDTO findById(Long id) {
        Doctor d = doctorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado."));
        return DoctorDTO.from(d);
    }

    @Transactional(readOnly = true)
    public List<TimeSlotDTO> findSlots(Long doctorId, LocalDate date) {
        checkDoctorExists(doctorId);
        return slotRepository.findByDoctorIdAndSlotDateAndBookedFalseOrderBySlotTimeAsc(doctorId, date)
                .stream().map(TimeSlotDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public List<LocalDate> findAvailableDates(Long doctorId, int limit) {
        checkDoctorExists(doctorId);
        return slotRepository.findAvailableDates(doctorId, LocalDate.now(), PageRequest.of(0, limit));
    }

    private void checkDoctorExists(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado.");
        }
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
