package com.example.mortgage.repository;

import com.example.mortgage.domain.UserEntity;
import com.example.mortgage.domain.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    
    /**
     * Find user by username.
     */
    Optional<UserEntity> findByUsername(String username);
    
    /**
     * Find user by email.
     */
    Optional<UserEntity> findByEmail(String email);
    
    /**
     * Find user by national ID.
     */
    Optional<UserEntity> findByNationalId(String nationalId);
    
    /**
     * Find users by role.
     */
    List<UserEntity> findByRole(UserRole role);
    
    /**
     * Find active users by role.
     */
    List<UserEntity> findByRoleAndIsActiveTrue(UserRole role);
    
    /**
     * Find users by role with pagination.
     */
    Page<UserEntity> findByRole(UserRole role, Pageable pageable);
    
    /**
     * Check if username exists.
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if email exists.
     */
    boolean existsByEmail(String email);
    
    /**
     * Check if national ID exists.
     */
    boolean existsByNationalId(String nationalId);
}
