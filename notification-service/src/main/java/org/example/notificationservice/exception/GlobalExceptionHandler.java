package org.example.notificationservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.example.common.error.ApiException;
import org.example.common.error.ErrorResponse;
import org.example.common.error.ErrorResponseFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        return build(HttpStatus.valueOf(ex.getStatus()), ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        if (message.isBlank()) {
            message = "The request contains invalid data.";
        }
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, HttpMessageNotReadableException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", safeMessage(ex, "The request is invalid."));
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponse> handleServiceUnavailable(ResourceAccessException ex) {
        log.warn("Downstream service unavailable: {}", ex.getMessage());
        return build(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", "A required service is temporarily unavailable. Please try again later.");
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ErrorResponse> handleRestClient(RestClientException ex) {
        log.warn("Downstream service error: {}", ex.getMessage());
        return build(HttpStatus.BAD_GATEWAY, "DOWNSTREAM_SERVICE_ERROR", "A required service returned an error. Please try again later.");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntime(RuntimeException ex) {
        String message = safeMessage(ex, "The operation could not be completed.");
        String lower = message.toLowerCase();
        if (lower.contains("not found")) {
            return build(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
        }
        if (lower.contains("not available") || lower.contains("insufficient") || lower.contains("already returned")) {
            return build(HttpStatus.CONFLICT, "BUSINESS_RULE_VIOLATION", message);
        }
        if (lower.contains("invalid") || lower.contains("required") || lower.contains("password")) {
            return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
        }
        log.warn("Handled runtime exception: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "REQUEST_FAILED", message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Unexpected server error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "An unexpected error occurred. Please try again later.");
    }

    private String formatFieldError(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }

    private String safeMessage(Exception ex, String fallback) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            return fallback;
        }
        if (message.contains("org.") || message.contains("java.") || message.contains("SQL") || message.length() > 180) {
            return fallback;
        }
        return message;
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String errorCode, String message) {
        return ResponseEntity.status(status).body(ErrorResponseFactory.of(message, errorCode));
    }
}
