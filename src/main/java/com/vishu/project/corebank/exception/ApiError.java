package com.vishu.project.corebank.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(Instant timestamp, int status, String error, String code,
                       String message, String path, Map<String, String> fieldErrors) {

    public static ApiError of(HttpStatus status, String code, String message, String path) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(),
                code, message, path, null);
    }

    public ApiError withFieldErrors(Map<String, String> fieldErrors) {
        return new ApiError(timestamp, status, error, code, message, path, fieldErrors);
    }
}
