package com.aias.model.dto;

import com.aias.model.validation.ValidRole;
import com.aias.model.validation.ValidStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Full update of a user. The username is immutable and therefore not part of this request. */
public record UpdateUserRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must be at most 150 characters")
        String fullName,

        @NotBlank(message = "Role is required")
        @ValidRole
        String role,

        @NotBlank(message = "Status is required")
        @ValidStatus
        String status) {
}
