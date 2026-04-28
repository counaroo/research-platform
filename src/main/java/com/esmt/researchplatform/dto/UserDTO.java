package com.esmt.researchplatform.dto;

public record UserDTO(
        Long id,
        String username,
        String email,
        String fullName,
        String role
) {}