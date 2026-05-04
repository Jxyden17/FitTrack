package nl.fitnessapi.api.repository.interfaces;

import nl.fitnessapi.api.model.WeightEntry;

import java.util.List;
import java.util.Optional;

public interface IWeightEntryRepository {
    List<WeightEntry> findAllByUserIdOrderByMeasuredAtDesc(Long userId);

    Optional<WeightEntry> findByIdAndUserId(Long id, Long userId);

    WeightEntry save(WeightEntry entry);

    void delete(WeightEntry entry);
}


