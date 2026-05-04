package nl.fitnessapi.api.service;

import nl.fitnessapi.api.dto.weight.request.WeightEntryRequest;
import nl.fitnessapi.api.dto.weight.response.WeightEntryResponse;
import nl.fitnessapi.api.exception.ResourceNotFoundException;
import nl.fitnessapi.api.model.WeightEntry;
import nl.fitnessapi.api.repository.interfaces.IWeightEntryRepository;
import nl.fitnessapi.api.service.interfaces.IWeightEntryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class WeightEntryService implements IWeightEntryService {
    private final IWeightEntryRepository weightEntryRepository;

    public WeightEntryService(IWeightEntryRepository weightEntryRepository) {
        this.weightEntryRepository = weightEntryRepository;
    }

    @Override
    public List<WeightEntryResponse> list(Long userId) {
        return weightEntryRepository.findAllByUserIdOrderByMeasuredAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public WeightEntryResponse create(Long userId, WeightEntryRequest request) {
        LocalDateTime now = LocalDateTime.now();
        WeightEntry entry = new WeightEntry();
        entry.setUserId(userId);
        entry.setWeightKg(request.weightKg());
        entry.setMeasuredAt(request.measuredAt());
        entry.setNote(normalizeNote(request.note()));
        entry.setCreatedAt(now);
        entry.setUpdatedAt(now);

        return toResponse(weightEntryRepository.save(entry));
    }

    @Override
    public WeightEntryResponse get(Long userId, Long entryId) {
        return toResponse(findEntry(userId, entryId));
    }

    @Override
    public WeightEntryResponse update(Long userId, Long entryId, WeightEntryRequest request) {
        WeightEntry entry = findEntry(userId, entryId);
        entry.setWeightKg(request.weightKg());
        entry.setMeasuredAt(request.measuredAt());
        entry.setNote(normalizeNote(request.note()));
        entry.setUpdatedAt(LocalDateTime.now());

        return toResponse(weightEntryRepository.save(entry));
    }

    @Override
    public void delete(Long userId, Long entryId) {
        weightEntryRepository.delete(findEntry(userId, entryId));
    }

    private WeightEntry findEntry(Long userId, Long entryId) {
        return weightEntryRepository.findByIdAndUserId(entryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Weight entry was not found."));
    }

    private String normalizeNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }

        return note.trim();
    }

    private WeightEntryResponse toResponse(WeightEntry entry) {
        return new WeightEntryResponse(
                entry.getId(),
                entry.getWeightKg(),
                entry.getMeasuredAt(),
                entry.getNote(),
                entry.getCreatedAt(),
                entry.getUpdatedAt()
        );
    }
}


