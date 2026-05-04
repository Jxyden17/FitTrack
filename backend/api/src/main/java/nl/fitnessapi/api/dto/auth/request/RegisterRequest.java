package nl.fitnessapi.api.dto.auth.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
        @NotBlank(message = "username is required.")
        @Pattern(
                regexp = "^[A-Za-z0-9_]{3,30}$",
                message = "username must be 3 to 30 characters and contain only letters, numbers, and underscore."
        )
        String username,

        @NotBlank(message = "password is required.")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "password must be at least 8 characters and include uppercase, lowercase, and a digit."
        )
        String password
) {
}


