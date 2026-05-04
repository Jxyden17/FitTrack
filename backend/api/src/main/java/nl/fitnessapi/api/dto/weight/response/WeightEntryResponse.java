package nl.fitnessapi.api.dto.weight.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WeightEntryResponse(
        Long id,
        BigDecimal weightKg,
        LocalDateTime measuredAt,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}


