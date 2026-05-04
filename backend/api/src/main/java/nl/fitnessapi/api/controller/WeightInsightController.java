package nl.fitnessapi.api.controller;

import nl.fitnessapi.api.dto.weight.response.WeightInsightsResponse;
import nl.fitnessapi.api.security.AuthenticatedUser;
import nl.fitnessapi.api.service.interfaces.IWeightInsightService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weight-insights")
public class WeightInsightController {
    private final IWeightInsightService weightInsightService;

    public WeightInsightController(IWeightInsightService weightInsightService) {
        this.weightInsightService = weightInsightService;
    }

    @GetMapping
    public WeightInsightsResponse get(Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();
        return weightInsightService.getInsights(authenticatedUser.userId());
    }
}


