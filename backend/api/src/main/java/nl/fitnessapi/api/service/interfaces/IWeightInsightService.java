package nl.fitnessapi.api.service.interfaces;

import nl.fitnessapi.api.dto.weight.response.WeightInsightsResponse;

public interface IWeightInsightService {
    WeightInsightsResponse getInsights(Long userId);
}


