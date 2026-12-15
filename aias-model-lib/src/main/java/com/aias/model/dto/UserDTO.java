package com.aias.model.dto;

import java.time.Instant;

/** Read model of a user. Timestamps are UTC instants. */
public record UserDTO(
        Long id,
        String username,
        String email,
        String fullName,
        String role,
        String status,
        Instant createdAt,
        Instant updatedAt) {
}
