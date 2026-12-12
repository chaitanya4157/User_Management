package com.chaitanya.usermanagement.dto;

import com.chaitanya.usermanagement.entity.Role;
import com.chaitanya.usermanagement.entity.Status;

/**
 * Response body returned to API clients.
 */
public record UserResponseDTO(Long id, String name, String email, String phone,
                              String department, Role role, Status status) {
}
