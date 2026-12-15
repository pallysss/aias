package com.aias.model.common;

import java.time.Instant;
import java.util.List;

/**
 * Uniform envelope for every JSON response of the platform.
 *
 * @param success   true for successful calls
 * @param message   human readable summary
 * @param data      payload (null for errors)
 * @param errorCode machine readable code (null for successes)
 * @param errors    field level validation errors (empty unless validation failed)
 * @param timestamp server time of the response
 */
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        String errorCode,
        List<FieldErrorDetail> errors,
        Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "Success", data, null, List.of(), Instant.now());
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, null, List.of(), Instant.now());
    }

    public static <T> ApiResponse<T> error(ErrorCode code, String message) {
        return new ApiResponse<>(false, message, null, code.name(), List.of(), Instant.now());
    }

    public static <T> ApiResponse<T> error(ErrorCode code, String message, List<FieldErrorDetail> errors) {
        return new ApiResponse<>(false, message, null, code.name(), errors, Instant.now());
    }
}
