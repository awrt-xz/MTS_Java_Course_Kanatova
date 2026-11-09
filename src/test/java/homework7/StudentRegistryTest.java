package homework7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.*;

import static homework7.StudentRegistry.findStudentsByGradeRange;
import static homework7.StudentRegistry.getTopNStudentsById;
import static org.junit.jupiter.api.Assertions.*;

public class StudentRegistryTest {

  public static List<Student> generate() {
    List<Student> list = new ArrayList<>();
    list.add(new Student(12335, "Женечек", 8.67));
    list.add(new Student(35784, "Артурчик", 3.45));
    list.add(new Student(67932, "Ванечек", 0.00));
    list.add(new Student(12282, "Санек", 10.0));
    list.add(new Student(457595, "Вовчик", 5.98));
    return list;
  }

  @ParameterizedTest
  @CsvSource({
      "0, Зиновий, 8.43",
      "-1, Игнатий, 2.45",
      "5559, Арсений Попов, 69.00",
      "33282, Дима Позов, 67.52",
      "32392, Сергей Матвиенко, -32.97",
      "69604, Антон Шастун, -45.34",
      "39330,'   ', 8.82",
      "28299,,2.56",
      "152127,'', 4.87",
      "75994, Олеся Иванченко, NaN"
  })
  void checkThrowStudent(int id, String name, double grade) {
    assertThrows(IllegalArgumentException.class, () -> new Student(id, name, grade));
  }

  @ParameterizedTest
  @CsvSource({
      "1818, Хрюша, 4.3",
      "801, Степашка, 10.0",
      "1562, Каркуша, 0.0",
  })
  void checkCorrectStudent(int id, String name, double grade) {
    assertDoesNotThrow(() -> new Student(id, name, grade));
  }

  @Test
  void checkCorrectEqual(){
    Student st1 = new Student(1991, "Карамелька", 2.36);
    Student st2 = new Student(1991, "Карамелька", 2.36);
    assertEquals(st1, st2);
    assertEquals(st1.hashCode(), st2.hashCode());
  }

  @ParameterizedTest
  @CsvSource({
      "-1.0, 5.0",
      "1.1, 11.1",
      "8.0, 2.0",
      "NaN, 10.0"
  })
  void checkThrowFindStudentsByGradeRange(double minGrade, double maxGrade) {
    Map<Integer, Student> students = new HashMap<>();
    List<Student> list = generate();
    for (int i = 0; i < list.size(); i++){
      students.put(list.get(i).id(), list.get(i));
    }
    assertThrows(IllegalArgumentException.class, () -> findStudentsByGradeRange(students, minGrade, maxGrade));
  }

  @Test
  void checkEqualFindStudentsByGradeRange() {
    Map<Integer, Student> students = new HashMap<>();
    List<Student> list = generate();
    for (int i = 0; i < list.size(); i++){
      students.put(list.get(i).id(), list.get(i));
    }

    assertEquals(new HashSet<> (new ArrayList<>()), new HashSet<> (findStudentsByGradeRange(new HashMap<>(), 0.0, 10.0)));

    double[] minGrade = new double[3];
    double[] maxGrade = new double[3];
    minGrade[0] = 3.45;
    maxGrade[0] = 5.98;
    ArrayList<Student> test1 = new ArrayList<>();
    test1.add(new Student(35784, "Артурчик", 3.45));
    test1.add(new Student(457595, "Вовчик", 5.98));
    assertEquals(new HashSet<>(test1), new HashSet<>(findStudentsByGradeRange(students, minGrade[0], maxGrade[0])));

    minGrade[1] = 0.0;
    maxGrade[1] = 9.0;
    ArrayList<Student> test2 = new ArrayList<>();
    test2.add(new Student(67932, "Ванечек", 0.00));
    test2.add(new Student(35784, "Артурчик", 3.45));
    test2.add(new Student(457595, "Вовчик", 5.98));
    test2.add(new Student(12335, "Женечек", 8.67));
    assertEquals(new HashSet<>(test2), new HashSet<>(findStudentsByGradeRange(students, minGrade[1], maxGrade[1])));

    minGrade[2] = 1.0;
    maxGrade[2] = 8.0;
    ArrayList<Student> test3 = new ArrayList<>();
    test3.add(new Student(35784, "Артурчик", 3.45));
    test3.add(new Student(457595, "Вовчик", 5.98));
    assertEquals(new HashSet<>(test3), new HashSet<>(findStudentsByGradeRange(students, minGrade[2], maxGrade[2])));
  }

  @Test
  void checkThrowGetTopNStudentsById() {
    NavigableMap<Integer, Student> students = new TreeMap<>(Comparator.reverseOrder());
    for (Student st : generate()){
      students.put(st.id(), st);
    }

    int n1 = -52;
    assertThrows(IllegalArgumentException.class, () -> getTopNStudentsById(students, n1));
  }

  @Test
  void checkEqualGetTopNStudentsById() {
    NavigableMap<Integer, Student> students = new TreeMap<>(Comparator.reverseOrder());
    for (Student st : generate()){
      students.put(st.id(), st);
    }

    assertEquals(new HashSet<> (new ArrayList<>()), new HashSet<> (getTopNStudentsById(new TreeMap<>(), 1)));

    int n1 = 3;
    ArrayList<Student> test1 = new ArrayList<>();
    test1.add(new Student(457595, "Вовчик", 5.98));
    test1.add(new Student(67932, "Ванечек", 0.00));
    test1.add(new Student(35784, "Артурчик", 3.45));
    assertEquals(test1, getTopNStudentsById(students, n1));

    int n2 = 0;
    assertEquals(new ArrayList<Student> (), getTopNStudentsById(students, n2));

    int n3 = 6;
    ArrayList<Student> test3 = new ArrayList<>();
    test3.add(new Student(457595, "Вовчик", 5.98));
    test3.add(new Student(67932, "Ванечек", 0.00));
    test3.add(new Student(35784, "Артурчик", 3.45));
    test3.add(new Student(12335, "Женечек", 8.67));
    test3.add(new Student(12282, "Санек", 10.0));
    assertEquals(test3, getTopNStudentsById(students, n3));
  }
}
