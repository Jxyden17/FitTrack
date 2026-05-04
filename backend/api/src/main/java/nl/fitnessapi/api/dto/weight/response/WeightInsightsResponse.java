package nl.fitnessapi.api.dto.weight.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record WeightInsightsResponse(
        BigDecimal latestWeightKg,
        LocalDateTime latestMeasuredAt,
        BigDecimal changeSincePreviousKg,
        BigDecimal fourWeekChangeKg,
        BigDecimal minWeightKg,
        BigDecimal maxWeightKg,
        List<WeeklyAverageResponse> weeklyAverages,
        String trendSummary
) {
}


