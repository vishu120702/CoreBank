package com.vishu.project.corebank.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------------- our business exceptions ----------------

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ApiError> handleAccountNotFound(AccountNotFoundException e, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorCode.ACCOUNT_NOT_FOUND, e.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiError> handleCustomerNotFound(CustomerNotFoundException e, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorCode.CUSTOMER_NOT_FOUND, e.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ApiError> handleInsufficientFunds(InsufficientFundsException e, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INSUFFICIENT_FUNDS, e.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MinimumBalanceViolationException.class)
    public ResponseEntity<ApiError> handleMinBalance(MinimumBalanceViolationException e, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.MINIMUM_BALANCE_VIOLATION, e.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException e, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_REQUEST, e.getMessage(), request.getRequestURI());
    }

    // ---------------- database / concurrency ----------------

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(DataIntegrityViolationException e, HttpServletRequest request) {
        log.warn("Constraint violation on {}: {}", request.getRequestURI(), e.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, ErrorCode.CONSTRAINT_VIOLATION,
                "Record already exists or violates a database constraint", request.getRequestURI());
    }

    // covers both optimistic (@Version) and pessimistic (row lock) failures
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ApiError> handleConcurrency(ConcurrencyFailureException e, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.CONCURRENT_MODIFICATION,
                "The account is being modified by another request. Please retry.", request.getRequestURI());
    }

    // ---------------- safety net: anything we did not expect ----------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception e, HttpServletRequest request) {
        log.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                "An unexpected error occurred. Please try again later.", request.getRequestURI());
    }

    // ---------------- Spring's own MVC errors, formatted our way ----------------

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.putIfAbsent(err.getField(), err.getDefaultMessage()));

        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED.name(),
                "Validation failed", pathOf(request)).withFieldErrors(fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        // e.g. "type": "SAVING" (not an enum value) or "amount": "abc" (not a number)
        if (ex.getCause() instanceof InvalidFormatException ife) {
            String field = "body";
            if (!ife.getPath().isEmpty()) {
                String name = ife.getPath().get(ife.getPath().size() - 1).getFieldName();
                if (name != null) {
                    field = name;
                }
            }
            String detail = "Invalid value '" + ife.getValue() + "'";
            if (ife.getTargetType() != null && ife.getTargetType().isEnum()) {
                detail += ". Allowed values: " + Arrays.stream(ife.getTargetType().getEnumConstants())
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
            }
            Map<String, String> fieldErrors = new LinkedHashMap<>();
            fieldErrors.put(field, detail);

            ApiError body = ApiError.of(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED.name(),
                    "Validation failed", pathOf(request)).withFieldErrors(fieldErrors);
            return ResponseEntity.badRequest().body(body);
        }

        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST, ErrorCode.MALFORMED_REQUEST.name(),
                "Request body is missing or is not valid JSON", pathOf(request));
        return ResponseEntity.badRequest().body(body);
    }

    // everything else Spring raises: wrong HTTP method (405), unknown URL (404),
    // missing/invalid query parameter (400), unsupported content type (415), ...
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {

        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        if (status == HttpStatus.INTERNAL_SERVER_ERROR) {
            log.error("Unhandled MVC exception for {}", pathOf(request), ex);
            return new ResponseEntity<>(ApiError.of(status, ErrorCode.INTERNAL_ERROR.name(),
                    "An unexpected error occurred. Please try again later.", pathOf(request)), headers, status);
        }
        String message = (body instanceof ProblemDetail problem && problem.getDetail() != null)
                ? problem.getDetail()
                : status.getReasonPhrase();
        if (ex instanceof ResponseStatusException response && response.getReason() != null) {
            message = response.getReason();
        }

        ApiError error = ApiError.of(status, status.name(), message, pathOf(request));
        return new ResponseEntity<>(error, headers, statusCode);
    }

    // ---------------- helpers ----------------

    private static ResponseEntity<ApiError> build(HttpStatus status, ErrorCode code, String message, String path) {
        return ResponseEntity.status(status).body(ApiError.of(status, code.name(), message, path));
    }

    private static String pathOf(WebRequest request) {
        return (request instanceof ServletWebRequest servletRequest)
                ? servletRequest.getRequest().getRequestURI()
                : null;
    }
}
