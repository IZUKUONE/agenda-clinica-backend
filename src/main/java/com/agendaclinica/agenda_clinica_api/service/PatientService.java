package com.agendaclinica.agenda_clinica_api.service;

import com.agendaclinica.agenda_clinica_api.dto.AuthResponse;
import com.agendaclinica.agenda_clinica_api.dto.LoginRequest;
import com.agendaclinica.agenda_clinica_api.dto.PatientDTO;
import com.agendaclinica.agenda_clinica_api.dto.RegisterRequest;
import com.agendaclinica.agenda_clinica_api.model.Patient;
import com.agendaclinica.agenda_clinica_api.repository.PatientRepository;
import com.agendaclinica.agenda_clinica_api.security.Cpf;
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
    private final SecureRandom random = new SecureRandom();

    /** Validade da sessão em horas (padrão 7 dias). Configure com app.session.ttl-hours. */
    @Value("${app.session.ttl-hours:168}")
    private long sessionTtlHours = 168;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String name = req.name().trim().replaceAll("\\s+", " ");
        if (name.length() < 3 || !name.contains(" ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe seu nome completo.");
        }
        if (!Cpf.isValid(req.cpf())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido. Confira os números.");
        }
        String phone = req.phone().replaceAll("\\D", "");
        if (phone.length() < 10 || phone.length() > 11) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Telefone inválido. Informe DDD e número.");
        }
        String cpf = Cpf.digits(req.cpf());
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com este e-mail. Use Entrar.");
        }
        if (repository.existsByCpf(cpf)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com este CPF. Use Entrar.");
        }

        Patient p = new Patient();
        p.setName(name);
        p.setCpf(cpf);
        p.setEmail(email);
        p.setPhone(phone);
        p.setBirthDate(req.birthDate());
        p.setPasswordHash(hasher.hash(req.password()));
        startSession(p);
        return new AuthResponse(p.getSessionToken(), PatientDTO.from(repository.save(p)));
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        Patient p = repository.findByEmail(req.email().trim().toLowerCase(Locale.ROOT))
                .filter(x -> hasher.matches(req.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos."));
        startSession(p);
        return new AuthResponse(p.getSessionToken(), PatientDTO.from(repository.save(p)));
    }

    @Transactional
    public void logout(String authorization) {
        repository.findBySessionToken(bearer(authorization)).ifPresent(p -> {
            p.setSessionToken(null);
            p.setSessionExpiresAt(null);
            repository.save(p);
        });
    }

    @Transactional(readOnly = true)
    public PatientDTO me(String authorization) {
        return PatientDTO.from(authenticate(authorization));
    }

    /** Id do paciente dono do token "Authorization: Bearer ..."; 401 se ausente ou inválido. */
    @Transactional(readOnly = true)
    public Long requirePatientId(String authorization) {
        return authenticate(authorization).getId();
    }

    private Patient authenticate(String authorization) {
        String token = bearer(authorization);
        if (token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre na sua conta para continuar.");
        }
        return repository.findBySessionToken(token)
                .filter(this::sessionActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sua sessão expirou. Entre novamente."));
    }

    private static String bearer(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) return "";
        return authorization.substring(7).trim();
    }

    private void startSession(Patient p) {
        p.setSessionToken(newToken());
        p.setSessionExpiresAt(Instant.now().plus(Duration.ofHours(sessionTtlHours)));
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
