package pr10;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.DoubleSummaryStatistics;
import pr8.Repair;

/** Demonstration of Stream API and the standard library, variant 11. */
public class Main {

    private static final Path DATA_FILE = Path.of("src", "main", "resources", "pr8", "repairs.txt");

    private Main() {
    }

    public static void main(String[] args) {
        RepairStreamService service = new RepairStreamService();

        try {
            List<Repair> repairs = service.loadRepairs(DATA_FILE);

            System.out.println("=== Практическая работа № 10. Stream API (вариант 11) ===");
            System.out.println("Загружено записей: " + repairs.size());

            System.out.println("\n=== 1. Фильтрация, map и сортировка ===");
            System.out.println("ID ремонтов стоимостью от 10000: "
                    + service.findExpensiveRepairIds(repairs));

            System.out.println("\n=== 2. Агрегатные операции ===");
            DoubleSummaryStatistics statistics = service.calculateCostStatistics(repairs);
            System.out.println("Количество ремонтов: " + statistics.getCount());
            System.out.println("Общая стоимость: " + statistics.getSum());
            System.out.println("Средняя стоимость: " + statistics.getAverage());

            System.out.println("\n=== 3. Проверка условий ===");
            System.out.println("Есть ремонт стоимостью от 10000: "
                    + service.hasExpensiveRepair(repairs));
            System.out.println("У всех ремонтов положительный ID: "
                    + service.allRepairsHaveValidIds(repairs));

            System.out.println("\n=== 4. Группировка по модели ===");
            Map<String, List<Repair>> grouped = service.groupByModel(repairs);
            grouped.forEach((model, modelRepairs) ->
                    System.out.println(model + ": " + modelRepairs.size() + " ремонтов"));

            System.out.println("\n=== 5. Поиск самого дорогого ремонта: Optional ===");
            demonstrateOptional(service, repairs, "Исходный список");

            System.out.println("\n=== 6. Проверка Optional на пустом списке ===");
            demonstrateOptional(service, List.of(), "Пустой список");

            System.out.println("\n=== 7. Duration ремонта ===");
            LocalDateTime startedAt = LocalDateTime.of(2026, 12, 10, 9, 0);
            LocalDateTime finishedAt = LocalDateTime.of(2026, 12, 11, 15, 30);
            Duration duration = service.calculateRepairDuration(startedAt, finishedAt);
            System.out.println("Начало: " + startedAt);
            System.out.println("Окончание: " + finishedAt);
            System.out.println("Для ремонта #8 продолжительность: "
                    + duration.toDaysPart() + " дн. "
                    + duration.toHoursPart() + " ч "
                    + duration.toMinutesPart() + " мин"
                    + " (всего " + duration.toHours() + " ч "
                    + duration.toMinutesPart() + " мин)");

        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Ошибка выполнения: " + exception.getMessage());
        }
    }

    private static void demonstrateOptional(
            RepairStreamService service, List<Repair> repairs, String listDescription) {
        Optional<Repair> best = service.findBest(repairs);

        String report = best
                .map(repair -> "Ремонт #" + repair.getId()
                        + ", модель: " + repair.getModel()
                        + ", стоимость: " + repair.getCost())
                .orElse("Нет данных");
        System.out.println(listDescription + " — результат map + orElse: " + report);

        try {
            Repair selected = best.orElseThrow(
                    () -> new NoSuchElementException(
                            "Нет данных для выбора самого дорогого ремонта"));
            System.out.println("Объект через orElseThrow: " + selected);
        } catch (NoSuchElementException exception) {
            System.out.println("Ожидаемое исключение: "
                    + exception.getClass().getSimpleName()
                    + " — " + exception.getMessage());
        }
    }
}
