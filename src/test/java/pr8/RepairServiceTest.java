package pr8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RepairServiceTest {
    @TempDir
    Path temporaryDirectory;

    private final RepairService service = new RepairService();

    @Test
    void loadsValidRowsAndSkipsMalformedRows() throws Exception {
        Path file = temporaryDirectory.resolve("repairs.txt");
        Files.writeString(file, "1;Model A;1000;0\nbad;row\n2;Model B;2500;1\n");

        List<Repair> repairs = service.load(file);

        assertEquals(2, repairs.size());
        assertEquals("Model A", repairs.get(0).getModel());
    }

    @Test
    void groupsByModelAndCollectsUniqueDoneValues() {
        List<Repair> repairs = List.of(
                new Repair(1, "Model A", 1000, false),
                new Repair(2, "Model A", 2000, true),
                new Repair(3, "Model B", 3000, true));

        assertEquals(2, service.groupByModel(repairs).get("Model A").size());
        assertEquals(2, service.uniqueDoneValues(repairs).size());
    }

    @Test
    void sortsTopThreeByDescendingCost() {
        List<Repair> repairs = List.of(
                new Repair(1, "A", 100, false),
                new Repair(2, "B", 500, true),
                new Repair(3, "C", 300, false),
                new Repair(4, "D", 900, true));

        List<Repair> top = service.topThreeByCost(repairs);

        assertEquals(900, top.get(0).getCost());
        assertEquals(500, top.get(1).getCost());
        assertEquals(300, top.get(2).getCost());
    }

    @Test
    void genericSumReturnsZeroForEmptyList() {
        Calculation<Repair> calculation = Repair::getCost;

        assertEquals(600, service.sum(List.of(
                new Repair(1, "A", 100, false),
                new Repair(2, "B", 500, true)), calculation));
        assertEquals(0, service.sum(List.of(), calculation));
    }

    @Test
    void thresholdCanProduceEmptySelection() {
        List<Repair> repairs = List.of(new Repair(1, "A", 100, false));
        List<Repair> selected =
                service.filter(repairs, repair -> repair.getCost() > 1_000_000);

        assertTrue(selected.isEmpty());
    }
}
