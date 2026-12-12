package com.chaitanya.usermanagement.dto;

import com.chaitanya.usermanagement.entity.Status;
import com.chaitanya.usermanagement.entity.User;
import org.springframework.stereotype.Component;

/**
 * Converts between entities and DTOs.
 */
@Component
public class UserMapper {

    public User toEntity(UserRequestDTO dto) {
        User user = new User();
        updateEntity(user, dto);
        return user;
    }

    public void updateEntity(User user, UserRequestDTO dto) {
        user.setName(dto.name().trim());
        user.setEmail(normalizeEmail(dto.email()));
        user.setPhone(dto.phone().trim());
        user.setDepartment(dto.department().trim());
        user.setRole(dto.role());
        user.setStatus(dto.status() != null ? dto.status() : Status.ACTIVE);
    }

    public UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getPhone(),
                user.getDepartment(), user.getRole(), user.getStatus());
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
