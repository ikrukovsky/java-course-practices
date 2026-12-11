package pr8;

/** Функция вычисления числового значения объекта. */
@FunctionalInterface
public interface Calculation<T> {
    double calculate(T value);
}
