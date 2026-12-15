package com.aias.model.common;

/** A single field-level validation problem. */
public record FieldErrorDetail(String field, String message) {
}
