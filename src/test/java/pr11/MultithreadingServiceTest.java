package pr11;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MultithreadingServiceTest {
  private final MultithreadingService service = new MultithreadingService();

  @Test
  void shouldPrintThirtyTaggedLinesAndJoinAllThreads() throws Exception {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
      service.printMessages(output);
    }

    String[] lines = bytes.toString(StandardCharsets.UTF_8).strip().split("\\R");
    assertEquals(30, lines.length);
    for (String line : lines) {
      assertTrue(line.matches("hotel#printer-[0-2]#([1-9]|10)"), line);
    }
    for (int printer = 0; printer < 3; printer++) {
      final String prefix = "hotel#printer-" + printer + "#";
      assertEquals(
          10, java.util.Arrays.stream(lines).filter(line -> line.startsWith(prefix)).count());
    }
    for (int round = 0; round < 10; round++) {
      assertEquals(
          3,
          java.util.Arrays.stream(lines, round * 3, round * 3 + 3)
              .map(line -> line.split("#")[1])
              .distinct()
              .count());
    }
  }

  @Test
  void synchronizedCounterMustMatchExpectedValue() throws Exception {
    assertEquals(400_000, service.runSynchronizedCounter());
  }

  @Test
  void atomicCounterMustMatchExpectedValue() throws Exception {
    assertEquals(400_000, service.runAtomicCounter());
  }

  @Test
  void unsafeCounterMustStayWithinPossibleRange() throws Exception {
    int result = service.runUnsafeCounter();
    assertTrue(result >= 0 && result <= 400_000, "Unsafe result: " + result);
  }

  @Test
  void parallelSumMustMatchSequentialReference() throws Exception {
    assertEquals(1_250_025_000L, service.calculateSequentialSum());
    assertEquals(service.calculateSequentialSum(), service.calculateParallelSum());
  }
}
