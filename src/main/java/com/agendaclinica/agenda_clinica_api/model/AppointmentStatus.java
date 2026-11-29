package com.agendaclinica.agenda_clinica_api.model;

public enum AppointmentStatus {
    SCHEDULED,
    CONFIRMED,
    COMPLETED,
    CANCELLED;

    public boolean isActive() {
        return this == SCHEDULED || this == CONFIRMED;
    }
}
