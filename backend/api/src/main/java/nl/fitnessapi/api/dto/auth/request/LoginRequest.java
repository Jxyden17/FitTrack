package nl.fitnessapi.api.dto.auth.request;

public record LoginRequest(
        String username,
        String password
) {
}


