package com.agendaclinica.agenda_clinica_api.model;

public enum AppointmentStatus {
    SCHEDULED,
    CONFIRMED,
    COMPLETED,
    CANCELLED;

    /** Consulta que ainda pode ser remarcada ou cancelada (se a data ainda não passou). */
    public boolean isActive() {
        return this == SCHEDULED || this == CONFIRMED;
    }
}
