package com.agendaclinica.agenda_clinica_api.security;

public final class Cpf {

    private Cpf() {}

    public static String digits(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    public static boolean hasValidFormat(String raw) {
        return digits(raw).length() == 11;
    }
}
