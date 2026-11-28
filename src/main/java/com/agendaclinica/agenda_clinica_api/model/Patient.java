package com.agendaclinica.agenda_clinica_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter @Setter @NoArgsConstructor
public class Patient {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // Colunas novas ficam nullable no banco só para o ddl-auto=update não falhar em bases antigas;
    // a obrigatoriedade é validada no cadastro.
    @Column(unique = true)
    private String cpf;          // somente dígitos

    @Column(unique = true)
    private String email;        // minúsculo

    private String phone;        // somente dígitos (com DDD)

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "session_token", unique = true)
    private String sessionToken;

    // Quando o token deixa de valer; nulo = sem sessão ativa (força novo login).
    @Column(name = "session_expires_at")
    private Instant sessionExpiresAt;
}
