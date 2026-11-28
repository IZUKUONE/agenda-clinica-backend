package com.agendaclinica.agenda_clinica_api.controller;

import com.agendaclinica.agenda_clinica_api.dto.AuthResponse;
import com.agendaclinica.agenda_clinica_api.dto.LoginRequest;
import com.agendaclinica.agenda_clinica_api.dto.PatientDTO;
import com.agendaclinica.agenda_clinica_api.dto.RegisterRequest;
import com.agendaclinica.agenda_clinica_api.security.RateLimiter;
import com.agendaclinica.agenda_clinica_api.service.PatientService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Locale;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private static final int LOGIN_MAX_FAILURES = 5;
    private static final Duration LOGIN_WINDOW = Duration.ofMinutes(15);
    private static final int REGISTER_MAX = 10;
    private static final Duration REGISTER_WINDOW = Duration.ofHours(1);

    private final PatientService service;
    private final RateLimiter limiter;

    /** Cadastro: cria a conta e já devolve o token de sessão. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        String key = "register|" + http.getRemoteAddr();
        limiter.requireNotBlocked(key, REGISTER_MAX, REGISTER_WINDOW);
        limiter.record(key, REGISTER_WINDOW);
        return service.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        String key = "login|" + http.getRemoteAddr() + "|" + request.email().trim().toLowerCase(Locale.ROOT);
        limiter.requireNotBlocked(key, LOGIN_MAX_FAILURES, LOGIN_WINDOW);
        try {
            AuthResponse response = service.login(request);
            limiter.clear(key);
            return response;
        } catch (ResponseStatusException e) {
            if (e.getStatusCode().value() == 401) limiter.record(key, LOGIN_WINDOW);
            throw e;
        }
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(name = "Authorization", required = false) String authorization) {
        service.logout(authorization);
    }

    @GetMapping("/me")
    public PatientDTO me(@RequestHeader(name = "Authorization", required = false) String authorization) {
        return service.me(authorization);
    }
}
