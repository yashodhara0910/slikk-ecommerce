package com.ecommerce.ecommerce.dto;

import com.ecommerce.ecommerce.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,

            @Size(max = 20, message = "Phone number is too long")
            String phone
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record UserProfileDto(
            Long id,
            String fullName,
            String email,
            String phone,
            Role role,
            boolean active,
            Instant createdAt
    ) {}

    public record AuthResponse(
            String token,
            UserProfileDto user
    ) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 100)
            String fullName,
            @Size(max = 20)
            String phone
    ) {}
}

