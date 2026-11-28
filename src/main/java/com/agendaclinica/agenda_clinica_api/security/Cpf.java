package com.agendaclinica.agenda_clinica_api.security;

public final class Cpf {

    private Cpf() {}

    public static String digits(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    /** Valida os dígitos verificadores do CPF (aceita com ou sem máscara). */
    public static boolean isValid(String raw) {
        String cpf = digits(raw);
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) return false;
        return check(cpf, 9) == cpf.charAt(9) - '0' && check(cpf, 10) == cpf.charAt(10) - '0';
    }

    private static int check(String cpf, int len) {
        int sum = 0;
        for (int i = 0; i < len; i++) sum += (cpf.charAt(i) - '0') * (len + 1 - i);
        int r = (sum * 10) % 11;
        return r == 10 ? 0 : r;
    }
}
