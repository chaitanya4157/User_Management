package com.chaitanya.usermanagement.controller;

import com.chaitanya.usermanagement.dto.UserRequestDTO;
import com.chaitanya.usermanagement.dto.UserResponseDTO;
import com.chaitanya.usermanagement.entity.Role;
import com.chaitanya.usermanagement.entity.Status;
import com.chaitanya.usermanagement.exception.DuplicateEmailException;
import com.chaitanya.usermanagement.exception.GlobalExceptionHandler;
import com.chaitanya.usermanagement.exception.UserNotFoundException;
import com.chaitanya.usermanagement.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests using a standalone MockMvc (no database or full Spring context needed).
 */
class UserControllerTest {

    private UserService userService;
    private MockMvc mockMvc;

    private static final String VALID_JSON = "{\"name\":\"Chaitanya\",\"email\":\"chaitanya@example.com\","
            + "\"phone\":\"9876543210\",\"department\":\"Engineering\",\"role\":\"EMPLOYEE\"}";

    private static UserResponseDTO sample() {
        return new UserResponseDTO(1L, "Chaitanya", "chaitanya@example.com", "9876543210",
                "Engineering", Role.EMPLOYEE, Status.ACTIVE);
    }

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createUser_returns201() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class))).thenReturn(sample());

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createUser_invalidBody_returns400WithFieldErrors() throws Exception {
        String bad = "{\"name\":\"\",\"email\":\"not-an-email\",\"phone\":\"123\",\"department\":\"\"}";

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.phone").exists())
                .andExpect(jsonPath("$.errors.department").exists())
                .andExpect(jsonPath("$.errors.role").exists());
    }

    @Test
    void createUser_invalidRoleValue_returns400() throws Exception {
        String bad = VALID_JSON.replace("EMPLOYEE", "BOSS");

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUser_duplicateEmail_returns409() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenThrow(new DuplicateEmailException("chaitanya@example.com"));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllUsers_returns200() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("chaitanya@example.com"))
                .andExpect(jsonPath("$[0].department").value("Engineering"));
    }

    @Test
    void search_returns200() throws Exception {
        when(userService.search("chai")).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/users/search").param("q", "chai"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Chaitanya"));
    }

    @Test
    void getUserById_notFound_returns404() throws Exception {
        when(userService.getUserById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: 99"));
    }

    @Test
    void updateUser_returns200() throws Exception {
        when(userService.updateUser(eq(1L), any(UserRequestDTO.class))).thenReturn(sample());

        mockMvc.perform(put("/api/users/1").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Engineering"));
    }

    @Test
    void deleteUser_returnsMessage() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted successfully"));
        verify(userService).deleteUser(1L);
    }
}
