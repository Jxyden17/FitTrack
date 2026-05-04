package nl.fitnessapi.api.service.interfaces;

import nl.fitnessapi.api.dto.weight.request.WeightEntryRequest;
import nl.fitnessapi.api.dto.weight.response.WeightEntryResponse;

import java.util.List;

public interface IWeightEntryService {
    List<WeightEntryResponse> list(Long userId);

    WeightEntryResponse create(Long userId, WeightEntryRequest request);

    WeightEntryResponse get(Long userId, Long entryId);

    WeightEntryResponse update(Long userId, Long entryId, WeightEntryRequest request);

    void delete(Long userId, Long entryId);
}


