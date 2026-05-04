package nl.fitnessapi.api.service.result;

import nl.fitnessapi.api.dto.auth.response.RefreshResponse;

public record RefreshResult(
        RefreshResponse response,
        String refreshToken,
        long refreshTokenExpiresIn
) {
}


