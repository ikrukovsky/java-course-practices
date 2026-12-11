package pr7;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class QueueTest {
  @Test
  void processesElementsInFifoOrder() {
    Queue<String> queue = new Queue<>();
    queue.enqueue("первый");
    queue.enqueue("второй");

    assertEquals("первый", queue.dequeue());
    assertEquals("второй", queue.dequeue());
    assertTrue(queue.isEmpty());
  }

  @Test
  void worksWithAnotherTypeParameter() {
    Queue<Integer> queue = new Queue<>();
    queue.enqueue(10);
    queue.enqueue(20);

    assertEquals(10, queue.peek());
    assertEquals(2, queue.size());
    assertEquals(10, queue.dequeue());
  }

  @Test
  void throwsWhenRemovingFromEmptyQueue() {
    Queue<String> queue = new Queue<>();

    assertThrows(NoSuchElementException.class, queue::dequeue);
  }

  @Test
  void throwsWhenReadingEmptyQueue() {
    Queue<Integer> queue = new Queue<>();

    assertThrows(NoSuchElementException.class, queue::peek);
  }

  @Test
  void clearsQueue() {
    Queue<String> queue = new Queue<>();
    queue.enqueue("пациент");
    queue.clear();

    assertTrue(queue.isEmpty());
    assertEquals(0, queue.size());
  }

  @Test
  void maintainsTailAfterRemovingLastElement() {
    Queue<Integer> queue = new Queue<>();
    queue.enqueue(1);
    assertEquals(1, queue.dequeue());
    queue.enqueue(2);

    assertEquals(2, queue.dequeue());
  }

  @Test
  void handlesNullElements() {
    Queue<String> queue = new Queue<>();
    queue.enqueue(null);

    assertFalse(queue.isEmpty());
    assertNull(queue.dequeue());
  }

  @Test
  void returnsIndexOfElementOrMinusOne() {
    List<String> names = List.of("Анна", "Борис", "Виктория");

    assertEquals(1, GenericUtils.indexOf(names, "Борис"));
    assertEquals(-1, GenericUtils.indexOf(names, "Глеб"));
  }

  @Test
  void findsIndexUsingPatientEquality() {
    List<Patient> patients = List.of(new Patient("Анна", 1), new Patient("Борис", 2));

    assertEquals(1, GenericUtils.indexOf(patients, new Patient("Борис", 2)));
  }

  @Test
  void copiesUsingPecsWildcards() {
    List<Integer> source = List.of(1, 2, 3);
    List<Number> destination = new ArrayList<>();

    GenericUtils.copy(source, destination);

    assertEquals(List.of(1, 2, 3), destination);
  }

  @Test
  void createsPairWithFactoryMethod() {
    Pair<Integer, String> pair = Pair.of(12, "Кабинет");

    assertEquals(12, pair.getFirst());
    assertEquals("Кабинет", pair.getSecond());
  }
}
