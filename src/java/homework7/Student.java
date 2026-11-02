package homework7;

/**
 * Неизменяемая модель студента.
 *
 * @param id    положительный уникальный идентификатор студента
 * @param name  имя студента, не пустое и не состоящее только из пробелов
 * @param grade оценка студента в диапазоне от 0.0 до 10.0 включительно
 */
public record Student(int id, String name, double grade) {

  /**
   * Создаёт студента, проверяя корректность данных.
   *
   * @throws IllegalArgumentException если {@code id <= 0}, если {@code name} равно {@code null}
   *         или пустое, или если {@code grade} вне диапазона [0.0, 10.0] (в том числе {@code NaN})
   */
  public Student {
    if (id <= 0) {
      throw new IllegalArgumentException("Идентификатор - положительное число! Идентификатор: " + id);
    }

    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Имя должно содержать хотя бы 1 символ!");
    }

    if (!(grade >= 0.0 && grade <= 10.0)) {
      throw new IllegalArgumentException("Оценка должна быть в промежутке [0.0; 10.0]. Оценка: " + grade);
    }
  }
}
