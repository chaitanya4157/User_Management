package com.chaitanya.usermanagement.service;

import com.chaitanya.usermanagement.dto.UserRequestDTO;
import com.chaitanya.usermanagement.dto.UserResponseDTO;

import java.util.List;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(Long id);

    UserResponseDTO updateUser(Long id, UserRequestDTO request);

    void deleteUser(Long id);

    List<UserResponseDTO> search(String keyword);
}
