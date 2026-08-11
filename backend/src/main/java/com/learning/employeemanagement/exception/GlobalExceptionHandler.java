package com.learning.employeemanagement.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * GLOBAL EXCEPTION HANDLER — RFC 9457 (Problem Details for HTTP APIs).
 *
 * Every error response is a {@link ProblemDetail} serialized as
 * {@code application/problem+json} with the standard members:
 *
 *   type     — URI identifying the problem category
 *   title    — short, human-readable summary (stable per type)
 *   status   — HTTP status code
 *   detail   — human-readable explanation specific to this occurrence
 *   instance — URI of the request that produced the problem
 *
 * plus extension members: {@code timestamp}, and {@code errors} for
 * validation failures.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Base URI for problem type identifiers. */
    private static final String TYPE_BASE = "https://api.employee-management.com/problems/";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());
        return problem(HttpStatus.NOT_FOUND, "resource-not-found", "Resource Not Found",
                ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicate(DuplicateResourceException ex, HttpServletRequest request) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        return problem(HttpStatus.CONFLICT, "duplicate-resource", "Duplicate Resource",
                ex.getMessage(), request);
    }

    /**
     * Triggered when @Valid on a @RequestBody fails.
     * Field errors are exposed via the "errors" extension member.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(err.getField(), err.getDefaultMessage());
        }
        log.warn("Validation failed: {}", fieldErrors);
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "validation-error", "Validation Failed",
                "One or more request fields are invalid.", request);
        pd.setProperty("errors", fieldErrors);
        return pd;
    }

    /**
     * Triggered when @Positive etc. on @PathVariable / @RequestParam fail.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> violations = new HashMap<>();
        ex.getConstraintViolations().forEach(v ->
                violations.put(v.getPropertyPath().toString(), v.getMessage()));
        log.warn("Constraint violation: {}", violations);
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "validation-error", "Validation Failed",
                "One or more request parameters are invalid.", request);
        pd.setProperty("errors", violations);
        return pd;
    }

    /**
     * Triggered when a path variable or request param can't be converted
     * (e.g. /employees/abc when id is Long).
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String detail = String.format("Parameter '%s' has invalid value '%s'.",
                ex.getName(), ex.getValue());
        return problem(HttpStatus.BAD_REQUEST, "type-mismatch", "Invalid Parameter",
                detail, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArg(IllegalArgumentException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "bad-request", "Bad Request",
                ex.getMessage(), request);
    }

    /**
     * Catch-all — last line of defence. Detail is deliberately generic so
     * internals don't leak to clients.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Internal Server Error",
                "An unexpected error occurred. Please try again later.", request);
    }

    private ProblemDetail problem(HttpStatus status, String typeSlug, String title,
                                  String detail, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create(TYPE_BASE + typeSlug));
        pd.setTitle(title);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }
}
