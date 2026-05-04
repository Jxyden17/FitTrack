package nl.fitnessapi.api.dto.weight.response;

import java.math.BigDecimal;

public record WeeklyAverageResponse(
        int year,
        int week,
        BigDecimal averageWeightKg,
        int entryCount
) {
}


