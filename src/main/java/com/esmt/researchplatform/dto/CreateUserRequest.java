package com.esmt.researchplatform.dto;

import jakarta.validation.constraints.*;

public record CreateUserRequest(
        @NotBlank String username,
        @NotBlank String password,
        @Email    String email,
        String fullName,
        @NotBlank String roleName
) {}