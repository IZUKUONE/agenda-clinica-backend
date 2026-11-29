package com.agendaclinica.agenda_clinica_api.service;

import com.agendaclinica.agenda_clinica_api.dto.AuthResponse;
import com.agendaclinica.agenda_clinica_api.dto.LoginRequest;
import com.agendaclinica.agenda_clinica_api.dto.PatientDTO;
import com.agendaclinica.agenda_clinica_api.dto.RegisterRequest;
import com.agendaclinica.agenda_clinica_api.model.Patient;
import com.agendaclinica.agenda_clinica_api.repository.PatientRepository;
import com.agendaclinica.agenda_clinica_api.security.Cpf;
import com.agendaclinica.agenda_clinica_api.security.DataProtector;
import com.agendaclinica.agenda_clinica_api.security.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository repository;
    private final PasswordHasher hasher;
    private final DataProtector protector;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.session.ttl-hours:168}")
    private long sessionTtlHours = 168;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String name = req.name().trim().replaceAll("\\s+", " ");
        if (name.length() < 3 || !name.contains(" ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe seu nome completo.");
        }
        if (!Cpf.hasValidFormat(req.cpf())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido. Informe os 11 números.");
        }
        String phone = req.phone().replaceAll("\\D", "");
        if (phone.length() < 10 || phone.length() > 11) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Telefone inválido. Informe DDD e número.");
        }
        String cpf = Cpf.digits(req.cpf());
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        String emailHash = protector.hash(email);
        String cpfHash = protector.hash(cpf);
        if (repository.existsByEmailHash(emailHash)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com este e-mail. Use Entrar.");
        }
        if (repository.existsByCpfHash(cpfHash)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com este CPF. Use Entrar.");
        }

        Patient p = new Patient();
        p.setName(name);
        p.setCpfHash(cpfHash);
        p.setEmailHash(emailHash);
        p.setEmail(email);
        p.setPhone(phone);
        p.setBirthDate(req.birthDate());
        p.setPasswordHash(hasher.hash(req.password()));
        String token = startSession(p);
        return new AuthResponse(token, PatientDTO.from(repository.save(p)));
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        Patient p = repository.findByEmailHash(protector.hash(req.email().trim().toLowerCase(Locale.ROOT)))
                .filter(x -> hasher.matches(req.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos."));
        String token = startSession(p);
        return new AuthResponse(token, PatientDTO.from(repository.save(p)));
    }

    @Transactional
    public void logout(String authorization) {
        repository.findBySessionToken(DataProtector.sha256(bearer(authorization))).ifPresent(p -> {
            p.setSessionToken(null);
            p.setSessionExpiresAt(null);
            repository.save(p);
        });
    }

    @Transactional(readOnly = true)
    public PatientDTO me(String authorization) {
        return PatientDTO.from(authenticate(authorization));
    }

    @Transactional(readOnly = true)
    public Long requirePatientId(String authorization) {
        return authenticate(authorization).getId();
    }

    private Patient authenticate(String authorization) {
        String token = bearer(authorization);
        if (token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre na sua conta para continuar.");
        }
        return repository.findBySessionToken(DataProtector.sha256(token))
                .filter(this::sessionActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sua sessão expirou. Entre novamente."));
    }

    private static String bearer(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) return "";
        return authorization.substring(7).trim();
    }

    private String startSession(Patient p) {
        String token = newToken();
        p.setSessionToken(DataProtector.sha256(token));
        p.setSessionExpiresAt(Instant.now().plus(Duration.ofHours(sessionTtlHours)));
        return token;
    }

    private boolean sessionActive(Patient p) {
        return p.getSessionExpiresAt() != null && p.getSessionExpiresAt().isAfter(Instant.now());
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
