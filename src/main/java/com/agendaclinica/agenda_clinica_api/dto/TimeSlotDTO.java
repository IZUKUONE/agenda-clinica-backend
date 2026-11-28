package com.agendaclinica.agenda_clinica_api.dto;
import com.agendaclinica.agenda_clinica_api.model.TimeSlot;

import java.time.LocalTime;

public record TimeSlotDTO(Long id, LocalTime time) {
    public static TimeSlotDTO from(TimeSlot slot) {
        return new TimeSlotDTO(slot.getId(), slot.getSlotTime());
    }
}
