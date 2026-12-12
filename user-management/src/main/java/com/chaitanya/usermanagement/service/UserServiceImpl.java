package com.chaitanya.usermanagement.service;

import com.chaitanya.usermanagement.dto.UserMapper;
import com.chaitanya.usermanagement.dto.UserRequestDTO;
import com.chaitanya.usermanagement.dto.UserResponseDTO;
import com.chaitanya.usermanagement.entity.User;
import com.chaitanya.usermanagement.exception.DuplicateEmailException;
import com.chaitanya.usermanagement.exception.UserNotFoundException;
import com.chaitanya.usermanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for user operations.
 *
 * @author Deshaboina Chaitanya
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper mapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper mapper) {
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public UserResponseDTO createUser(UserRequestDTO request) {
        String email = UserMapper.normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        User saved = userRepository.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public UserResponseDTO updateUser(Long id, UserRequestDTO request) {
        User user = findOrThrow(id);
        String email = UserMapper.normalizeEmail(request.email());
        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateEmailException(email);
        }
        mapper.updateEntity(user, request);
        return mapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findOrThrow(id);
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> search(String keyword) {
        String k = keyword.trim();
        return userRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCase(k, k, k)
                .stream().map(mapper::toResponse).toList();
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }
}
