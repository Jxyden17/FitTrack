package nl.fitnessapi.api.dto;

import nl.fitnessapi.api.model.enums.UserRole;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        UserRole role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}


