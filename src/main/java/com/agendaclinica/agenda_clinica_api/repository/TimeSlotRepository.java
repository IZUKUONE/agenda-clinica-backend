package com.agendaclinica.agenda_clinica_api.repository;
import com.agendaclinica.agenda_clinica_api.model.TimeSlot;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    Optional<TimeSlot> findFirstByDoctorIdAndBookedFalseAndSlotDateAfterOrderBySlotDateAscSlotTimeAsc(
            Long doctorId, LocalDate date);

    List<TimeSlot> findByDoctorIdAndSlotDateAndBookedFalseOrderBySlotTimeAsc(Long doctorId, LocalDate date);

    Optional<TimeSlot> findByDoctorIdAndSlotDateAndSlotTime(Long doctorId, LocalDate date, LocalTime time);

    Optional<TimeSlot> findFirstByDoctorIdAndSlotDateGreaterThanEqualAndSlotTimeAndBookedFalseOrderBySlotDateAsc(
            Long doctorId, LocalDate date, LocalTime time);

    List<TimeSlot> findByDoctorIdAndSlotDateBetween(Long doctorId, LocalDate from, LocalDate to);

    @Query("select max(s.slotDate) from TimeSlot s where s.doctor.id = :doctorId")
    LocalDate findLastSlotDate(@Param("doctorId") Long doctorId);

    @Query("select distinct s.slotTime from TimeSlot s where s.doctor.id = :doctorId order by s.slotTime")
    List<LocalTime> findDistinctSlotTimes(@Param("doctorId") Long doctorId);

    @Query("""
            select distinct s.slotDate from TimeSlot s
            where s.doctor.id = :doctorId and s.booked = false and s.slotDate > :from
            order by s.slotDate
            """)
    List<LocalDate> findAvailableDates(@Param("doctorId") Long doctorId,
                                       @Param("from") LocalDate from,
                                       Pageable pageable);
}
