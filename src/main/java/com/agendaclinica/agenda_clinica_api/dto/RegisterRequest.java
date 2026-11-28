package com.agendaclinica.agenda_clinica_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegisterRequest(
        @NotBlank(message = "Informe seu nome completo.") @Size(max = 120, message = "Nome muito longo.") String name,
        @NotBlank(message = "Informe seu CPF.") String cpf,
        @NotBlank(message = "Informe seu e-mail.") @Email(message = "E-mail inválido.") String email,
        @NotBlank(message = "Informe seu telefone com DDD.") String phone,
        @NotNull(message = "Informe sua data de nascimento.") @Past(message = "Data de nascimento inválida.") LocalDate birthDate,
        @NotBlank(message = "Crie uma senha.") @Size(min = 8, max = 100, message = "A senha deve ter pelo menos 8 caracteres.") String password) {
}
