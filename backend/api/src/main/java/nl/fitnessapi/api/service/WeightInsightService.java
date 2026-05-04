package nl.fitnessapi.api.service;

import nl.fitnessapi.api.dto.weight.response.WeeklyAverageResponse;
import nl.fitnessapi.api.dto.weight.response.WeightInsightsResponse;
import nl.fitnessapi.api.model.WeightEntry;
import nl.fitnessapi.api.repository.interfaces.IWeightEntryRepository;
import nl.fitnessapi.api.service.interfaces.IWeightInsightService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class WeightInsightService implements IWeightInsightService {
    private static final WeekFields ISO_WEEK_FIELDS = WeekFields.ISO;

    private final IWeightEntryRepository weightEntryRepository;

    public WeightInsightService(IWeightEntryRepository weightEntryRepository) {
        this.weightEntryRepository = weightEntryRepository;
    }

    @Override
    public WeightInsightsResponse getInsights(Long userId) {
        List<WeightEntry> entries = weightEntryRepository.findAllByUserIdOrderByMeasuredAtDesc(userId);

        if (entries.isEmpty()) {
            return new WeightInsightsResponse(null, null, null, null, null, null, List.of(), "No entries yet");
        }

        WeightEntry latest = entries.getFirst();
        BigDecimal changeSincePrevious = entries.size() > 1
                ? diff(latest.getWeightKg(), entries.get(1).getWeightKg())
                : null;
        BigDecimal fourWeekChange = calculateFourWeekChange(entries, latest);

        return new WeightInsightsResponse(
                scale(latest.getWeightKg()),
                latest.getMeasuredAt(),
                changeSincePrevious,
                fourWeekChange,
                min(entries),
                max(entries),
                weeklyAverages(entries),
                trendSummary(fourWeekChange != null ? fourWeekChange : changeSincePrevious)
        );
    }

    private BigDecimal calculateFourWeekChange(List<WeightEntry> entries, WeightEntry latest) {
        WeightEntry oldestInsideWindow = entries.stream()
                .filter(entry -> !entry.getMeasuredAt().isBefore(latest.getMeasuredAt().minusDays(28)))
                .min(Comparator.comparing(WeightEntry::getMeasuredAt))
                .orElse(null);

        if (oldestInsideWindow == null || oldestInsideWindow.getId().equals(latest.getId())) {
            return null;
        }

        return diff(latest.getWeightKg(), oldestInsideWindow.getWeightKg());
    }

    private List<WeeklyAverageResponse> weeklyAverages(List<WeightEntry> entries) {
        Map<WeekKey, List<WeightEntry>> groupedEntries = new LinkedHashMap<>();

        for (WeightEntry entry : entries) {
            WeekKey key = new WeekKey(
                    entry.getMeasuredAt().get(ISO_WEEK_FIELDS.weekBasedYear()),
                    entry.getMeasuredAt().get(ISO_WEEK_FIELDS.weekOfWeekBasedYear())
            );
            groupedEntries.computeIfAbsent(key, ignored -> new ArrayList<>()).add(entry);
        }

        return groupedEntries.entrySet().stream()
                .map(entry -> new WeeklyAverageResponse(
                        entry.getKey().year(),
                        entry.getKey().week(),
                        average(entry.getValue()),
                        entry.getValue().size()
                ))
                .toList();
    }

    private BigDecimal average(List<WeightEntry> entries) {
        BigDecimal total = entries.stream()
                .map(WeightEntry::getWeightKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(BigDecimal.valueOf(entries.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal min(List<WeightEntry> entries) {
        return entries.stream()
                .map(WeightEntry::getWeightKg)
                .min(BigDecimal::compareTo)
                .map(this::scale)
                .orElse(null);
    }

    private BigDecimal max(List<WeightEntry> entries) {
        return entries.stream()
                .map(WeightEntry::getWeightKg)
                .max(BigDecimal::compareTo)
                .map(this::scale)
                .orElse(null);
    }

    private BigDecimal diff(BigDecimal current, BigDecimal previous) {
        return scale(current.subtract(previous));
    }

    private BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String trendSummary(BigDecimal change) {
        if (change == null || change.compareTo(new BigDecimal("0.10")) < 0 && change.compareTo(new BigDecimal("-0.10")) > 0) {
            return "Weight is stable";
        }

        return change.signum() < 0 ? "Weight is trending down" : "Weight is trending up";
    }

    private record WeekKey(int year, int week) {
    }
}


