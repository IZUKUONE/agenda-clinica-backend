package com.agendaclinica.agenda_clinica_api.exception;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/** Devolve erros como { "status": 409, "message": "..." }, em português, para o front exibir. */
@RestControllerAdvice
public class ApiExceptionHandler {

    public record ApiError(int status, String message) {}

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleStatus(ResponseStatusException ex) {
        String message = ex.getReason() != null ? ex.getReason() : "Não foi possível concluir a solicitação.";
        return ResponseEntity.status(ex.getStatusCode()).body(new ApiError(ex.getStatusCode().value(), message));
    }

    /** Duas pessoas reservando o mesmo horário ao mesmo tempo (@Version do TimeSlot). */
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ApiError> handleConflict(Exception ex) {
        return build(HttpStatus.CONFLICT, "Esse horário acabou de ser ocupado. Escolha outro horário.");
    }

    /** Violação de unicidade que escapou das checagens (ex.: dois cadastros simultâneos com o mesmo e-mail). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(Exception ex) {
        return build(HttpStatus.CONFLICT, "Esses dados já estão cadastrados ou foram alterados. Tente novamente.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getDefaultMessage())
                .orElse("Dados inválidos.");
        return build(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, "Requisição inválida. Confira os dados enviados.");
    }

    private static ResponseEntity<ApiError> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiError(status.value(), message));
    }
}
