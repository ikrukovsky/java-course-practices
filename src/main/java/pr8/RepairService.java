package pr8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** Сервис загрузки и анализа записей о ремонтах. */
public class RepairService {
    public List<Repair> load(Path file) throws IOException {
        List<Repair> repairs = new ArrayList<>();
        List<String> lines = Files.readAllLines(file);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            try {
                String[] parts = line.split(";", -1);
                if (parts.length != 4) {
                    throw new IllegalArgumentException("ожидалось 4 поля");
                }
                int id = Integer.parseInt(parts[0].trim());
                String model = parts[1].trim();
                double cost = Double.parseDouble(parts[2].trim());
                String doneValue = parts[3].trim();
                if (!doneValue.equals("0") && !doneValue.equals("1")) {
                    throw new IllegalArgumentException("done должен быть 0 или 1");
                }
                repairs.add(new Repair(id, model, cost, doneValue.equals("1")));
            } catch (IllegalArgumentException exception) {
                System.out.println("Строка " + (i + 1) + " пропущена: " + exception.getMessage());
            }
        }
        return repairs;
    }

    public Map<String, List<Repair>> groupByModel(List<Repair> repairs) {
        Map<String, List<Repair>> grouped = new HashMap<>();
        for (Repair repair : repairs) {
            grouped.computeIfAbsent(repair.getModel(), key -> new ArrayList<>()).add(repair);
        }
        return grouped;
    }

    public Set<Boolean> uniqueDoneValues(List<Repair> repairs) {
        Set<Boolean> values = new HashSet<>();
        for (Repair repair : repairs) {
            values.add(repair.isDone());
        }
        return values;
    }

    public List<Repair> topThreeByCost(List<Repair> repairs) {
        List<Repair> sorted = new ArrayList<>(repairs);
        sorted.sort(Comparator.comparingDouble(Repair::getCost).reversed());
        return new ArrayList<>(sorted.subList(0, Math.min(3, sorted.size())));
    }

    public List<Repair> filter(List<Repair> repairs, Predicate<Repair> predicate) {
        List<Repair> result = new ArrayList<>();
        for (Repair repair : repairs) {
            if (predicate.test(repair)) {
                result.add(repair);
            }
        }
        return result;
    }

    public void printMapped(
            List<Repair> repairs,
            Function<Repair, String> formatter,
            Consumer<String> printer) {
        for (Repair repair : repairs) {
            printer.accept(formatter.apply(repair));
        }
    }

    public <T> double sum(List<T> values, Calculation<T> calculation) {
        double result = 0.0;
        for (T value : values) {
            result += calculation.calculate(value);
        }
        return result;
    }

    public void printReport(List<Repair> repairs) {
        System.out.println("Всего записей: " + repairs.size());
        for (Repair repair : repairs) {
            System.out.println(repair);
        }
    }
}
