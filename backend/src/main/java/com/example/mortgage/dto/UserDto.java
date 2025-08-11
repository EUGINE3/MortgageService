package com.example.mortgage.dto;

import com.example.mortgage.domain.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDto {
    
    public UUID id;
    
    @NotBlank(message = "Username is required")
    @Size(max = 100, message = "Username must not exceed 100 characters")
    public String username;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    public String email;
    
    @Size(max = 64, message = "National ID must not exceed 64 characters")
    public String nationalId;
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    public String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    public String lastName;
    
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    public String phoneNumber;
    
    @NotNull(message = "Role is required")
    public UserRole role;
    
    public Boolean isActive;
    
    public OffsetDateTime createdAt;
    
    public OffsetDateTime updatedAt;
    
    // Constructors
    public UserDto() {}
    
    public UserDto(UUID id, String username, String email, String firstName, String lastName, 
                  UserRole role, Boolean isActive, OffsetDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }
}
