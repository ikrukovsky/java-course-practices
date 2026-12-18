package pr11;

import java.util.concurrent.ExecutionException;

/** Демонстрация многопоточности для практической работы №11, вариант 11. */
public class Main {
  public static void main(String[] args) throws InterruptedException, ExecutionException {
    MultithreadingService service = new MultithreadingService();

    System.out.println("=== Задание 1. Потоки и join() ===");
    service.printMessages(System.out);

    System.out.println("\n=== Задание 2. Гонка данных и синхронизация ===");
    System.out.println("Ожидаемое значение: " + MultithreadingService.EXPECTED_COUNTER_VALUE);
    System.out.println("Unsafe: " + service.runUnsafeCounter());
    System.out.println("synchronized: " + service.runSynchronizedCounter());
    System.out.println("AtomicInteger: " + service.runAtomicCounter());

    System.out.println("\n=== Задание 3. ExecutorService и Future ===");
    long parallel = service.calculateParallelSum();
    long sequential = service.calculateSequentialSum();
    System.out.println("Параллельная сумма: " + parallel);
    System.out.println("Однопоточный эталон: " + sequential);
    System.out.println("Результаты совпадают: " + (parallel == sequential));
    System.out.println("Ожидаемая сумма: 1250025000");
  }
}
