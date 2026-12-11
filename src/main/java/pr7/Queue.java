package pr7;

import java.util.NoSuchElementException;

/**
 * Простая обобщённая очередь, работающая по принципу FIFO.
 *
 * @param <T> тип хранимых элементов
 */
public class Queue<T> {
  private Node<T> head;
  private Node<T> tail;
  private int size;

  /** Добавляет элемент в конец очереди. */
  public void enqueue(T value) {
    Node<T> node = new Node<>(value);
    if (isEmpty()) {
      head = node;
    } else {
      tail.next = node;
    }
    tail = node;
    size++;
  }

  /**
   * Удаляет и возвращает первый элемент очереди.
   *
   * @return первый элемент
   * @throws NoSuchElementException если очередь пуста
   */
  public T dequeue() {
    if (isEmpty()) {
      throw new NoSuchElementException("Очередь пуста.");
    }

    T value = head.value;
    head = head.next;
    size--;

    if (head == null) {
      tail = null;
    }

    return value;
  }

  /**
   * Возвращает первый элемент без удаления.
   *
   * @return первый элемент
   * @throws NoSuchElementException если очередь пуста
   */
  public T peek() {
    if (isEmpty()) {
      throw new NoSuchElementException("Очередь пуста.");
    }
    return head.value;
  }

  /** Проверяет, пуста ли очередь. */
  public boolean isEmpty() {
    return size == 0;
  }

  /** Возвращает количество элементов. */
  public int size() {
    return size;
  }

  /** Удаляет все элементы очереди. */
  public void clear() {
    head = null;
    tail = null;
    size = 0;
  }

  @Override
  public String toString() {
    StringBuilder result = new StringBuilder("[");
    Node<T> current = head;

    while (current != null) {
      result.append(current.value);
      current = current.next;
      if (current != null) {
        result.append(", ");
      }
    }

    return result.append("]").toString();
  }

  private static class Node<E> {
    private final E value;
    private Node<E> next;

    private Node(E value) {
      this.value = value;
    }
  }
}
