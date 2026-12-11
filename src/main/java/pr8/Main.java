package pr8;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** Демонстрация коллекций и функциональных интерфейсов, вариант 11. */
public class Main {
    private static final Path DATA_FILE = Path.of("src/main/resources/pr8/repairs.txt");

    private Main() {
    }

    public static void main(String[] args) {
        RepairService service = new RepairService();
        try {
            List<Repair> repairs = service.load(DATA_FILE);
            System.out.println("=== Исходный список ===");
            Runnable report = () -> service.printReport(repairs);
            report.run();

            System.out.println("\n=== Группировка по модели ===");
            Map<String, List<Repair>> grouped = service.groupByModel(repairs);
            for (Map.Entry<String, List<Repair>> entry : grouped.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue().size() + " ремонтов");
            }

            System.out.println("\n=== Уникальные значения done ===");
            Set<Boolean> uniqueDone = service.uniqueDoneValues(repairs);
            System.out.println(uniqueDone);
            System.out.println("Размер списка: " + repairs.size()
                    + ", размер Set: " + uniqueDone.size());

            System.out.println("\n=== Топ-3 по стоимости (по убыванию) ===");
            for (Repair repair : service.topThreeByCost(repairs)) {
                System.out.println(repair);
            }

            System.out.println("\n=== Отбор по двум порогам стоимости ===");
            double firstThreshold = 5000.0;
            Predicate<Repair> expensive = repair -> repair.getCost() > firstThreshold;
            List<Repair> firstSelection = service.filter(repairs, expensive);
            System.out.println("Стоимость > " + firstThreshold + ": " + firstSelection.size());

            double secondThreshold = 1_000_000.0;
            Predicate<Repair> veryExpensive = repair -> repair.getCost() > secondThreshold;
            List<Repair> secondSelection = service.filter(repairs, veryExpensive);
            System.out.println("Стоимость > " + secondThreshold + ": " + secondSelection.size());

            Function<Repair, String> formatter =
                    repair -> "Ремонт #" + repair.getId() + ", стоимость: " + repair.getCost();
            Consumer<String> printer = System.out::println;
            System.out.println("\n=== Строки отчёта для первого отбора ===");
            service.printMapped(firstSelection, formatter, printer);

            Calculation<Repair> costCalculation = Repair::getCost;
            System.out.println("\n=== Суммы стоимостей ===");
            System.out.println("Исходный список: " + service.sum(repairs, costCalculation));
            System.out.println("Первый отбор: " + service.sum(firstSelection, costCalculation));
            System.out.println("Второй отбор: " + service.sum(secondSelection, costCalculation));
            System.out.println("Пустой список: " + service.sum(List.of(), costCalculation));
        } catch (IOException exception) {
            System.err.println("Не удалось прочитать файл: " + exception.getMessage());
        }
    }
}
