package com.agendaclinica.agenda_clinica_api.security;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limitador de tentativas simples, em memória (janela fixa por chave).
 * Funciona bem para uma única instância da API; com várias instâncias, cada uma conta separado.
 */
@Component
public class RateLimiter {

    private record Window(long start, long windowMs, int count) {}

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    /** Lança 429 se a chave já atingiu o máximo dentro da janela. */
    public void requireNotBlocked(String key, int max, Duration window) {
        Window w = windows.get(key);
        if (w != null && System.currentTimeMillis() - w.start() < window.toMillis() && w.count() >= max) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas. Aguarde alguns minutos e tente novamente.");
        }
    }

    /** Conta uma ocorrência para a chave (reinicia a janela se ela já expirou). */
    public void record(String key, Duration window) {
        long now = System.currentTimeMillis();
        long windowMs = window.toMillis();
        windows.compute(key, (k, w) -> (w == null || now - w.start() >= w.windowMs())
                ? new Window(now, windowMs, 1)
                : new Window(w.start(), w.windowMs(), w.count() + 1));
        if (windows.size() > CLEANUP_THRESHOLD) {
            windows.values().removeIf(w -> now - w.start() >= w.windowMs());
        }
    }

    public void clear(String key) {
        windows.remove(key);
    }
}
