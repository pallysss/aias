package com.aias.model.common;

/** Machine-readable error codes returned in {@link ApiResponse#errorCode()}. */
public enum ErrorCode {
    VALIDATION_ERROR,
    MALFORMED_REQUEST,
    BAD_REQUEST,
    UNAUTHORIZED,
    INVALID_CREDENTIALS,
    FORBIDDEN,
    NOT_FOUND,
    DUPLICATE_RESOURCE,
    INTERNAL_ERROR;

    /** Maps an HTTP status code to the closest error code. */
    public static ErrorCode fromStatus(int status) {
        return switch (status) {
            case 400 -> BAD_REQUEST;
            case 401 -> UNAUTHORIZED;
            case 403 -> FORBIDDEN;
            case 404 -> NOT_FOUND;
            case 409 -> DUPLICATE_RESOURCE;
            default -> status >= 500 ? INTERNAL_ERROR : BAD_REQUEST;
        };
    }
}
