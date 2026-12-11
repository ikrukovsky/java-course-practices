package pr7;

import java.util.List;
import java.util.Objects;

/** Обобщённые вспомогательные методы для практической работы. */
public final class GenericUtils {
  private GenericUtils() {}

  /**
   * Находит индекс первого вхождения элемента в списке.
   *
   * @param elements список для поиска
   * @param target искомый элемент
   * @param <T> тип элементов
   * @return индекс элемента или -1, если элемент не найден
   */
  public static <T> int indexOf(List<? extends T> elements, T target) {
    for (int i = 0; i < elements.size(); i++) {
      if (Objects.equals(elements.get(i), target)) {
        return i;
      }
    }
    return -1;
  }

  /**
   * Копирует элементы из списка-источника в список-приёмник.
   *
   * @param source источник элементов (Producer — extends)
   * @param destination приёмник элементов (Consumer — super)
   * @param <T> общий тип копируемых элементов
   */
  public static <T> void copy(List<? extends T> source, List<? super T> destination) {
    for (T element : source) {
      destination.add(element);
    }
  }
}
