/** Обобщенный функциональный интерфейс для получения числового значения. */
@FunctionalInterface
public interface Calculation<T> {
  /** Возвращает числовое значение переданного объекта. */
  double calculate(T value);
}
