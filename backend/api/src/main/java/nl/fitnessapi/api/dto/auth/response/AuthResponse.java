package nl.fitnessapi.api.dto.auth.response;

import nl.fitnessapi.api.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
}


