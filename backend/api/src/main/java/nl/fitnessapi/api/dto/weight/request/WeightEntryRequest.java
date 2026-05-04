package nl.fitnessapi.api.dto.weight.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WeightEntryRequest(
        @NotNull(message = "weightKg is required.")
        @DecimalMin(value = "20.0", message = "weightKg must be at least 20.0.")
        @DecimalMax(value = "500.0", message = "weightKg must be at most 500.0.")
        BigDecimal weightKg,

        @NotNull(message = "measuredAt is required.")
        LocalDateTime measuredAt,

        @Size(max = 500, message = "note must be at most 500 characters.")
        String note
) {
}


