package com.aias.model.dto;

import com.aias.model.validation.ValidRole;
import com.aias.model.validation.ValidStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be 3 to 50 characters")
        @Pattern(regexp = "^[A-Za-z0-9._-]*$", message = "Username may only contain letters, digits, dot, underscore and hyphen")
        String username,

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
