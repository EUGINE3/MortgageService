package com.example.mortgage.users.service;

import com.example.mortgage.users.domain.UserEntity;
import com.example.mortgage.users.dto.UserDto;
import com.example.mortgage.users.mapper.UserMapper;
import com.example.mortgage.users.repository.UserRepository;
import com.example.mortgage.shared.common.enums.UserRole;
import com.example.mortgage.shared.exception.UserNotFoundException;
import com.example.mortgage.shared.exception.DuplicateResourceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing users.
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    /**
     * Create a new user.
     */
    @PreAuthorize("hasRole('OFFICER')")
    public UserDto create(UserDto dto) {
        logger.info("Creating new user with username: {}", dto.username);

        // Validate uniqueness
        validateUserUniqueness(dto);

        // Create user entity
        UserEntity user = userMapper.toEntity(dto);
        user.setIsActive(true);

        // Save user
        UserEntity savedUser = userRepository.save(user);

        logger.info("User created with ID: {}", savedUser.getId());
        return userMapper.toDto(savedUser);
    }

    /**
     * Get user by ID.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and #id == authentication.principal.id)")
    @Transactional(readOnly = true)
    public UserDto getById(UUID id) {
        logger.debug("Retrieving user with ID: {}", id);

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        return userMapper.toDto(user);
    }

    /**
     * Get user by username.
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> getByUsername(String username) {
        logger.debug("Retrieving user with username: {}", username);

        return userRepository.findByUsername(username)
                .map(userMapper::toDto);
    }

    /**
     * Get user by email.
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> getByEmail(String email) {
        logger.debug("Retrieving user with email: {}", email);

        return userRepository.findByEmail(email)
                .map(userMapper::toDto);
    }

    /**
     * Get all users with pagination.
     */
    @PreAuthorize("hasRole('OFFICER')")
    @Transactional(readOnly = true)
    public Page<UserDto> getAll(Pageable pageable) {
        logger.debug("Retrieving all users with pagination");

        return userRepository.findAll(pageable)
                .map(userMapper::toDto);
    }

    /**
     * Get users by role.
     */
    @PreAuthorize("hasRole('OFFICER')")
    @Transactional(readOnly = true)
    public List<UserDto> getByRole(UserRole role) {
        logger.debug("Retrieving users with role: {}", role);

        return userRepository.findByRole(role)
                .stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Update user.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and #id == authentication.principal.id)")
    public UserDto update(UUID id, UserDto dto) {
        logger.info("Updating user with ID: {}", id);

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        // Validate uniqueness if username or email changed
        if (!user.getUsername().equals(dto.username) || !user.getEmail().equals(dto.email)) {
            validateUserUniqueness(dto, id);
        }

        // Update user entity
        userMapper.updateEntity(dto, user);

        // Save user
        UserEntity updatedUser = userRepository.save(user);

        logger.info("User updated with ID: {}", updatedUser.getId());
        return userMapper.toDto(updatedUser);
    }

    /**
     * Deactivate user.
     */
    @PreAuthorize("hasRole('OFFICER')")
    public UserDto deactivate(UUID id) {
        logger.info("Deactivating user with ID: {}", id);

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        user.setIsActive(false);
        UserEntity updatedUser = userRepository.save(user);

        logger.info("User deactivated with ID: {}", updatedUser.getId());
        return userMapper.toDto(updatedUser);
    }

    /**
     * Activate user.
     */
    @PreAuthorize("hasRole('OFFICER')")
    public UserDto activate(UUID id) {
        logger.info("Activating user with ID: {}", id);

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        user.setIsActive(true);
        UserEntity updatedUser = userRepository.save(user);

        logger.info("User activated with ID: {}", updatedUser.getId());
        return userMapper.toDto(updatedUser);
    }

    private void validateUserUniqueness(UserDto dto) {
        validateUserUniqueness(dto, null);
    }

    private void validateUserUniqueness(UserDto dto, UUID excludeId) {
        // Check username uniqueness
        if (userRepository.existsByUsername(dto.username)) {
            Optional<UserEntity> existingUser = userRepository.findByUsername(dto.username);
            if (existingUser.isPresent() && (excludeId == null || !existingUser.get().getId().equals(excludeId))) {
                throw new DuplicateResourceException("Username already exists: " + dto.username);
            }
        }

        // Check email uniqueness
        if (userRepository.existsByEmail(dto.email)) {
            Optional<UserEntity> existingUser = userRepository.findByEmail(dto.email);
            if (existingUser.isPresent() && (excludeId == null || !existingUser.get().getId().equals(excludeId))) {
                throw new DuplicateResourceException("Email already exists: " + dto.email);
            }
        }

        // Check national ID uniqueness if provided
        if (dto.nationalId != null && userRepository.existsByNationalId(dto.nationalId)) {
            Optional<UserEntity> existingUser = userRepository.findByNationalId(dto.nationalId);
            if (existingUser.isPresent() && (excludeId == null || !existingUser.get().getId().equals(excludeId))) {
                throw new DuplicateResourceException("National ID already exists: " + dto.nationalId);
            }
        }
    }
}
