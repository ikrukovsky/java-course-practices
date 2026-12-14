package pr10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import pr8.Repair;

/** Stream API operations for practical work 10, variant 11. */
public class RepairStreamService {

    /**
     * Loads repair records from the practical 8 data file using Files.lines and Stream.
     * Expected format: id;model;cost;done(0/1).
     */
    public List<Repair> loadRepairs(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .map(this::parseRepair)
                    .toList();
        }
    }

    private Repair parseRepair(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Ожидалось 4 поля в записи: " + line);
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String model = parts[1].trim();
            double cost = Double.parseDouble(parts[2].trim());
            String doneValue = parts[3].trim();

            if (!doneValue.equals("0") && !doneValue.equals("1")) {
                throw new IllegalArgumentException("Поле done должно быть 0 или 1: " + line);
            }

            return new Repair(id, model, cost, doneValue.equals("1"));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Некорректные числовые данные: " + line, exception);
        }
    }

    /**
     * Variant 11: select repairs costing at least 10,000 and return their IDs
     * in ascending order.
     */
    public List<Integer> findExpensiveRepairIds(List<Repair> repairs) {
        return repairs.stream()
                .filter(repair -> repair.getCost() >= 10_000)
                .map(Repair::getId)
                .sorted()
                .toList();
    }

    /** Calculates count, sum and average repair cost in one stream traversal. */
    public DoubleSummaryStatistics calculateCostStatistics(List<Repair> repairs) {
        return repairs.stream()
                .mapToDouble(Repair::getCost)
                .summaryStatistics();
    }

    /** Demonstrates anyMatch and allMatch terminal operations. */
    public boolean hasExpensiveRepair(List<Repair> repairs) {
        return repairs.stream().anyMatch(repair -> repair.getCost() >= 10_000);
    }

    public boolean allRepairsHaveValidIds(List<Repair> repairs) {
        return repairs.stream().allMatch(repair -> repair.getId() > 0);
    }

    /** Variant 11: group repair records by equipment model. */
    public Map<String, List<Repair>> groupByModel(List<Repair> repairs) {
        return repairs.stream()
                .collect(Collectors.groupingBy(Repair::getModel));
    }

    /** Variant 11: return the repair with the maximum cost, or Optional.empty(). */
    public Optional<Repair> findBest(List<Repair> repairs) {
        return repairs.stream()
                .max(java.util.Comparator.comparingDouble(Repair::getCost));
    }

    /** Calculates elapsed time between repair start and finish. */
    public Duration calculateRepairDuration(
            LocalDateTime startedAt, LocalDateTime finishedAt) {
        if (startedAt == null || finishedAt == null) {
            throw new IllegalArgumentException("Даты начала и окончания ремонта обязательны");
        }
        if (finishedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("Окончание ремонта не может быть раньше начала");
        }
        return Duration.between(startedAt, finishedAt);
    }
}
