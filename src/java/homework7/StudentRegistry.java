package homework7;

import java.util.*;

/**
 * Утилиты для построения реестра студентов и выборки из него.
 * <p>
 * Методы выборки не изменяют переданные карты и всегда возвращают
 * новый изменяемый {@link ArrayList}.
 */
public class StudentRegistry {
  /**
   * Строит {@link HashMap}, где ключ — идентификатор студента.
   *
   * @param list список студентов
   * @return новая карта «id → студент»
   * @throws IllegalArgumentException если в списке есть два студента с одинаковым id
   */
  public static HashMap<Integer, Student> studentList(List<Student> list) {
    HashMap<Integer, Student> students = new HashMap<>();
    for (Student st : list) {
      if (students.containsKey(st.id())) {
        throw new IllegalArgumentException("Студент с таким id уже был! Id: " + st.id());
      }
      students.put(st.id(), st);
    }
    return students;
  }

  /**
   * Строит {@link TreeMap}, где ключ — идентификатор студента,
   * а ключи отсортированы по убыванию.
   *
   * @param list список студентов
   * @return новая карта «id → студент» с порядком ключей по убыванию
   * @throws IllegalArgumentException если в списке есть два студента с одинаковым id
   */
  public static TreeMap<Integer, Student> sortStudentList(List<Student> list) {
    TreeMap<Integer, Student> students = new TreeMap<>(Comparator.reverseOrder());
    for (Student st : list) {
      if (students.containsKey(st.id())) {
        throw new IllegalArgumentException("Студент с таким id уже был! Id: " + st.id());
      }
      students.put(st.id(), st);
    }
    return students;
  }

  /**
   * Возвращает студентов, чья оценка лежит в диапазоне
   * [{@code minGrade}, {@code maxGrade}] включительно.
   * <p>
   * Порядок студентов в результате не определён. Переданная карта не изменяется.
   *
   * @param students карта «id → студент»
   * @param minGrade нижняя граница диапазона, включительно
   * @param maxGrade верхняя граница диапазона, включительно
   * @return новый изменяемый список подходящих студентов; пустой, если таких нет
   * @throws IllegalArgumentException если {@code minGrade > maxGrade}, если любая граница
   *         вне диапазона [0.0, 10.0] или равна {@code NaN}
   */
  public static List<Student> findStudentsByGradeRange(Map<Integer, Student> students, double minGrade, double maxGrade) {
    if (minGrade > maxGrade || !(minGrade >= 0.0) || !(maxGrade <= 10.0)) {
      throw new IllegalArgumentException("Невалидный диапазон! Должно быть: minGrade <= maxGrade, minGrade и maxGrade от 0.0 до 10.0.");
    }
    List<Student> rangeStudents = new ArrayList<>();
    for (Integer key : students.keySet()) {
      double grade = students.get(key).grade();
      if (grade >= minGrade && grade <= maxGrade) {
        rangeStudents.add(students.get(key));
      }
    }
    return rangeStudents;
  }

  /**
   * Возвращает не более {@code n} студентов с наибольшими идентификаторами
   * в порядке убывания id.
   * <p>
   * Карта должна быть создана с сортировкой ключей по убыванию:
   * метод берёт первые {@code n} значений в её собственном порядке.
   * Переданная карта не изменяется.
   *
   * @param students карта «id → студент», отсортированная по убыванию ключей
   * @param n максимальное количество студентов в результате
   * @return новый изменяемый список; пустой при {@code n == 0},
   *         все студенты карты, если {@code n} больше её размера
   * @throws IllegalArgumentException если {@code n < 0}
   */
  public static List<Student> getTopNStudentsById(NavigableMap<Integer, Student> students, int n) {
    if (n < 0) {
      throw new IllegalArgumentException("Количество элементов должно быть неотрицательным.");
    }
    List<Student> rateStudents = new ArrayList<>();
    if (n == 0) {
      return rateStudents;
    }
    int counter = 0;
    for (Integer key : students.keySet()) {
      rateStudents.add(students.get(key));
      counter++;
      if (counter == n) {
        break;
      }
    }
    return rateStudents;
  }
}
