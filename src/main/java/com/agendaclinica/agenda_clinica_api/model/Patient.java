package com.agendaclinica.agenda_clinica_api.model;

import com.agendaclinica.agenda_clinica_api.security.EncryptedLocalDateConverter;
import com.agendaclinica.agenda_clinica_api.security.EncryptedStringConverter;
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

    @Column(nullable = false, columnDefinition = "text")
    @Convert(converter = EncryptedStringConverter.class)
    private String name;

    @Column(name = "cpf_hash", unique = true, length = 64)
    private String cpfHash;

    @Column(name = "email_hash", unique = true, length = 64)
    private String emailHash;

    @Column(columnDefinition = "text")
    @Convert(converter = EncryptedStringConverter.class)
    private String email;

    @Column(columnDefinition = "text")
    @Convert(converter = EncryptedStringConverter.class)
    private String phone;

    @Column(name = "birth_date_enc", columnDefinition = "text")
    @Convert(converter = EncryptedLocalDateConverter.class)
    private LocalDate birthDate;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "session_token", unique = true)
    private String sessionToken;

    @Column(name = "session_expires_at")
    private Instant sessionExpiresAt;
}
