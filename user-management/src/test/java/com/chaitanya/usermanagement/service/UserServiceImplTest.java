package com.chaitanya.usermanagement.service;

import com.chaitanya.usermanagement.dto.UserMapper;
import com.chaitanya.usermanagement.dto.UserRequestDTO;
import com.chaitanya.usermanagement.dto.UserResponseDTO;
import com.chaitanya.usermanagement.entity.Role;
import com.chaitanya.usermanagement.entity.Status;
import com.chaitanya.usermanagement.entity.User;
import com.chaitanya.usermanagement.exception.DuplicateEmailException;
import com.chaitanya.usermanagement.exception.UserNotFoundException;
import com.chaitanya.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, new UserMapper());
    }

    private User savedUser(Long id, String name, String email) {
        User u = new User(name, email, "9876543210", "Engineering", Role.EMPLOYEE, Status.ACTIVE);
        u.setId(id);
        return u;
    }

    private UserRequestDTO request(String name, String email) {
        return new UserRequestDTO(name, email, "9876543210", "Engineering", Role.EMPLOYEE, null);
    }

    @Test
    void createUser_savesAndDefaultsStatusToActive() {
        when(userRepository.existsByEmail("chaitanya@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserResponseDTO result = userService.createUser(request("Chaitanya", "Chaitanya@Example.com"));

        assertEquals(1L, result.id());
        assertEquals("chaitanya@example.com", result.email());
        assertEquals(Status.ACTIVE, result.status());
        assertEquals(Role.EMPLOYEE, result.role());
    }

    @Test
    void createUser_duplicateEmail_throwsException() {
        when(userRepository.existsByEmail("ravi@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> userService.createUser(request("Ravi", "ravi@example.com")));
        verify(userRepository, never()).save(any());
    }

    @Test
    void getAllUsers_returnsAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(
                savedUser(1L, "A", "a@example.com"),
                savedUser(2L, "B", "b@example.com")));

        assertEquals(2, userService.getAllUsers().size());
    }

    @Test
    void getUserById_found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser(1L, "A", "a@example.com")));

        assertEquals("A", userService.getUserById(1L).name());
    }

    @Test
    void getUserById_notFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    void updateUser_updatesRoleAndStatus() {
        User existing = savedUser(1L, "Old", "old@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailAndIdNot("new@example.com", 1L)).thenReturn(false);
        when(userRepository.save(existing)).thenReturn(existing);

        UserRequestDTO update = new UserRequestDTO("New", "new@example.com", "9123456789",
                "Finance", Role.MANAGER, Status.INACTIVE);
        UserResponseDTO result = userService.updateUser(1L, update);

        assertEquals("New", result.name());
        assertEquals("new@example.com", result.email());
        assertEquals("Finance", result.department());
        assertEquals(Role.MANAGER, result.role());
        assertEquals(Status.INACTIVE, result.status());
    }

    @Test
    void updateUser_emailUsedByAnotherUser_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser(1L, "A", "a@example.com")));
        when(userRepository.existsByEmailAndIdNot("b@example.com", 1L)).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> userService.updateUser(1L, request("A", "b@example.com")));
    }

    @Test
    void updateUser_notFound_throwsException() {
        when(userRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(5L, request("A", "a@example.com")));
    }

    @Test
    void deleteUser_deletesExistingUser() {
        User existing = savedUser(1L, "A", "a@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.deleteUser(1L);

        verify(userRepository).delete(existing);
    }

    @Test
    void deleteUser_notFound_throwsException() {
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(7L));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void search_returnsMatchingUsers() {
        when(userRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
                        anyString(), anyString(), anyString()))
                .thenReturn(List.of(savedUser(1L, "Chaitanya", "c@example.com")));

        List<UserResponseDTO> result = userService.search("  chai ");

        assertEquals(1, result.size());
        assertEquals("Chaitanya", result.get(0).name());
    }
}
