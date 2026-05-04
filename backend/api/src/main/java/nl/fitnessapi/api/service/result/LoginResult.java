package nl.fitnessapi.api.service.result;

import nl.fitnessapi.api.dto.auth.response.AuthResponse;

public record LoginResult(
        AuthResponse response,
        String refreshToken,
        long refreshTokenExpiresIn
) {
}


