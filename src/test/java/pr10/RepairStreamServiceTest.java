package pr10;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pr8.Repair;

class RepairStreamServiceTest {

    @TempDir
    Path temporaryDirectory;

    private final RepairStreamService service = new RepairStreamService();

    private List<Repair> sampleRepairs() {
        return List.of(
                new Repair(1, "Canon iR2520", 3500, true),
                new Repair(2, "HP LaserJet Pro", 4200, false),
                new Repair(3, "Canon iR2520", 12000, true),
                new Repair(4, "Epson L3150", 2600, false),
                new Repair(5, "HP LaserJet Pro", 9100, true));
    }

    @Test
    void loadsRepairsWithFilesLinesAndStream() throws Exception {
        Path file = temporaryDirectory.resolve("repairs.txt");
        Files.writeString(file,
                "# id;model;cost;done(0/1)\n"
                        + "1;Model A;1000;0\n"
                        + "\n"
                        + "2;Model B;2500;1\n");

        List<Repair> repairs = service.loadRepairs(file);

        assertEquals(2, repairs.size());
        assertEquals("Model A", repairs.get(0).getModel());
        assertEquals(2500.0, repairs.get(1).getCost());
    }

    @Test
    void filtersMapsAndSortsExpensiveRepairIds() {
        List<Integer> ids = service.findExpensiveRepairIds(sampleRepairs());

        assertEquals(List.of(3), ids);
    }

    @Test
    void calculatesCountSumAndAverage() {
        var statistics = service.calculateCostStatistics(sampleRepairs());

        assertEquals(5, statistics.getCount());
        assertEquals(31_400.0, statistics.getSum());
        assertEquals(6_280.0, statistics.getAverage());
    }

    @Test
    void evaluatesAnyMatchAndAllMatch() {
        assertTrue(service.hasExpensiveRepair(sampleRepairs()));
        assertTrue(service.allRepairsHaveValidIds(sampleRepairs()));
        assertFalse(service.hasExpensiveRepair(List.of(
                new Repair(1, "Model A", 1000, false))));
    }

    @Test
    void groupsRepairsByModel() {
        Map<String, List<Repair>> grouped = service.groupByModel(sampleRepairs());

        assertEquals(2, grouped.get("Canon iR2520").size());
        assertEquals(2, grouped.get("HP LaserJet Pro").size());
    }

    @Test
    void findsRepairWithMaximumCostAndReturnsEmptyForEmptyList() {
        Optional<Repair> best = service.findBest(sampleRepairs());

        assertEquals(3, best.map(Repair::getId).orElse(-1));
        assertTrue(service.findBest(List.of()).isEmpty());
    }

    @Test
    void optionalCanProduceFallbackAndThrowForEmptyList() {
        Optional<Repair> empty = service.findBest(List.of());

        String report = empty
                .map(repair -> "Ремонт #" + repair.getId())
                .orElse("Нет данных");
        assertEquals("Нет данных", report);

        assertThrows(NoSuchElementException.class,
                () -> empty.orElseThrow(
                        () -> new NoSuchElementException("Нет данных")));
    }

    @Test
    void calculatesRepairDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 9, 0);
        LocalDateTime finish = LocalDateTime.of(2026, 12, 11, 15, 30);

        Duration duration = service.calculateRepairDuration(start, finish);

        assertEquals(Duration.ofHours(30).plusMinutes(30), duration);
    }

    @Test
    void rejectsFinishBeforeStart() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 11, 12, 0);
        LocalDateTime finish = LocalDateTime.of(2026, 12, 10, 12, 0);

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateRepairDuration(start, finish));
    }
}
