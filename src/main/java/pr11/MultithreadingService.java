package pr11;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Реализация заданий практической работы №11 для варианта 11. */
public class MultithreadingService {
  public static final String THEME = "hotel";
  public static final int PRINTER_THREADS = 3;
  public static final int MESSAGES_PER_THREAD = 10;
  public static final int COUNTER_THREADS = 4;
  public static final int ITERATIONS_PER_THREAD = 100_000;
  public static final int EXPECTED_COUNTER_VALUE = 400_000;
  public static final int RANGE_END = 50_000;
  public static final int SEGMENTS = 4;
  private static final int POOL_SIZE = 4;

  /** Запускает потоки печати и дожидается завершения каждого из них. */
  public void printMessages(PrintStream output) throws InterruptedException {
    List<Thread> threads = new ArrayList<>();
    CyclicBarrier lineBarrier = new CyclicBarrier(PRINTER_THREADS);
    for (int i = 0; i < PRINTER_THREADS; i++) {
      Thread thread =
          new Thread(
              () -> {
                for (int line = 1; line <= MESSAGES_PER_THREAD; line++) {
                  output.println(THEME + "#" + Thread.currentThread().getName() + "#" + line);
                  try {
                    lineBarrier.await();
                  } catch (InterruptedException exception) {
                    lineBarrier.reset();
                    Thread.currentThread().interrupt();
                    return;
                  } catch (BrokenBarrierException exception) {
                    throw new IllegalStateException("Барьер печати был нарушен", exception);
                  }
                }
              },
              "printer-" + i);
      threads.add(thread);
    }

    for (Thread thread : threads) {
      thread.start();
    }
    for (Thread thread : threads) {
      thread.join();
    }
  }

  /** Небезопасный счётчик: чтение, изменение и запись не являются одной операцией. */
  public int runUnsafeCounter() throws InterruptedException {
    final class UnsafeCounter {
      private int value;

      void increment() {
        int current = value;
        Thread.yield();
        value = current + 1;
      }
    }

    UnsafeCounter counter = new UnsafeCounter();
    runCounterThreads(counter::increment);
    return counter.value;
  }

  /** Потокобезопасный счётчик с использованием synchronized. */
  public int runSynchronizedCounter() throws InterruptedException {
    final class SynchronizedCounter {
      private int value;

      synchronized void increment() {
        value++;
      }
    }

    SynchronizedCounter counter = new SynchronizedCounter();
    runCounterThreads(counter::increment);
    return counter.value;
  }

  /** Потокобезопасный счётчик на основе AtomicInteger. */
  public int runAtomicCounter() throws InterruptedException {
    AtomicInteger counter = new AtomicInteger();
    runCounterThreads(counter::incrementAndGet);
    return counter.get();
  }

  private void runCounterThreads(Runnable increment) throws InterruptedException {
    CountDownLatch ready = new CountDownLatch(COUNTER_THREADS);
    CountDownLatch start = new CountDownLatch(1);
    List<Thread> threads = new ArrayList<>();

    for (int i = 0; i < COUNTER_THREADS; i++) {
      Thread thread =
          new Thread(
              () -> {
                ready.countDown();
                try {
                  start.await();
                  for (int j = 0; j < ITERATIONS_PER_THREAD; j++) {
                    increment.run();
                  }
                } catch (InterruptedException exception) {
                  Thread.currentThread().interrupt();
                }
              },
              "counter-" + i);
      threads.add(thread);
      thread.start();
    }

    ready.await();
    start.countDown();
    for (Thread thread : threads) {
      thread.join();
    }
  }

  /** Вычисляет сумму [1; 50000] параллельно через Callable и Future. */
  public long calculateParallelSum() throws InterruptedException, ExecutionException {
    ExecutorService executor = Executors.newFixedThreadPool(POOL_SIZE);
    List<Future<Long>> futures = new ArrayList<>();

    try {
      int segmentSize = RANGE_END / SEGMENTS;
      for (int i = 0; i < SEGMENTS; i++) {
        int start = i * segmentSize + 1;
        int end = (i == SEGMENTS - 1) ? RANGE_END : (i + 1) * segmentSize;
        Callable<Long> task = () -> sumRange(start, end);
        futures.add(executor.submit(task));
      }

      long total = 0;
      for (Future<Long> future : futures) {
        total += future.get();
      }
      return total;
    } finally {
      executor.shutdown();
      if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
        executor.shutdownNow();
      }
    }
  }

  /** Однопоточный эталон для проверки параллельного вычисления. */
  public long calculateSequentialSum() {
    return sumRange(1, RANGE_END);
  }

  private long sumRange(int start, int end) {
    long sum = 0;
    for (int number = start; number <= end; number++) {
      sum += number;
    }
    return sum;
  }
}
