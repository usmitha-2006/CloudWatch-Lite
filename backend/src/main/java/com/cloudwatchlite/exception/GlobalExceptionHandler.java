package com.cloudwatchlite.exception;

import com.cloudwatchlite.dto.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/** Turns every failure into the same JSON shape ({@link ApiError}) and never leaks stack traces. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiError> handleInvalid(InvalidRequestException ex, WebRequest request) {
        return build(400, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(MetricsUnavailableException.class)
    public ResponseEntity<ApiError> handleUnavailable(MetricsUnavailableException ex, WebRequest request) {
        return build(503, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();
        return build(400, "Validation failed", request, details);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        return build(400, "Invalid value for parameter '" + ex.getName() + "'", request, List.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, WebRequest request) {
        return build(400, "Request body is missing or is not valid JSON", request, List.of());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiError> handleDatabase(DataAccessException ex, WebRequest request) {
        log.error("Database error while handling request", ex);
        return build(503, "The database is currently unavailable", request, List.of());
    }

    /** Everything else: standard Spring MVC errors (404, 405, 415, ...) keep their status; the rest is a 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAny(Exception ex, WebRequest request) {
        if (ex instanceof ErrorResponse errorResponse) {
            int status = errorResponse.getStatusCode().value();
            String detail = errorResponse.getBody().getDetail();
            return build(status, detail != null ? detail : reason(status), request, List.of());
        }
        log.error("Unhandled exception", ex);
        return build(500, "Unexpected server error", request, List.of());
    }

    private ResponseEntity<ApiError> build(int status, String message, WebRequest request, List<String> details) {
        ApiError body = new ApiError(java.time.Instant.now(), status, reason(status), message,
                request.getDescription(false).replaceFirst("^uri=", ""), details);
        return ResponseEntity.status(status).body(body);
    }

    private static String reason(int status) {
        HttpStatus resolved = HttpStatus.resolve(status);
        return resolved != null ? resolved.getReasonPhrase() : "Error";
    }
}
