package nl.fitnessapi.api.security;

import nl.fitnessapi.api.model.enums.UserRole;

public record AuthenticatedUser(
        Long userId,
        String username,
        UserRole role
) {
}


