package com.chaitanya.usermanagement.dto;

import com.chaitanya.usermanagement.entity.Role;
import com.chaitanya.usermanagement.entity.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Incoming request body for create and update operations.
 * "status" is optional: a new user is ACTIVE by default.
 */
public record UserRequestDTO(

        @NotBlank(message = "Name must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @NotBlank(message = "Phone must not be blank")
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Phone must be a valid 10-digit mobile number")
        String phone,

        @NotBlank(message = "Department must not be blank")
        @Size(max = 100, message = "Department must be at most 100 characters")
        String department,

        @NotNull(message = "Role is required (ADMIN, MANAGER or EMPLOYEE)")
        Role role,

        Status status
) {
}
