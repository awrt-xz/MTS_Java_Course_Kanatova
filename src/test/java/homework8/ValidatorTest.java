package homework8;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class ValidatorTest {
  static class User {
    @NotNull
    @Size(min = 2, max = 50)
    private String name;

    @Email
    private String email;

    @Range(min = 0, max = 150)
    private Integer age;

    User(String name, String email, Integer age) {
      this.name = name;
      this.email = email;
      this.age = age;
    }
  }

  static class SizeModel {
    @Size(min = 2, max = 5)
    private String value;

    SizeModel(String value) {
      this.value = value;
    }
  }

  static class RangeModel {
    @Range(min = 0, max = 10)
    private int value;

    RangeModel(int value) {
      this.value = value;
    }
  }

  static class Parent {
    @NotNull
    private String parentField;
  }

  static class Child extends Parent {
    @NotNull
    private String childField;

    @NotNull
    private static String staticField;
  }

  static class InvalidBounds {
    @Size(min = 5, max = 2)
    private String value = "abc";
  }

  static class UnsupportedType {
    @Size(min = 1, max = 5)
    private Integer value;
  }

  private static Set<String> annotationNames(ValidationResult result) {
    return result.getErrors().stream()
        .map(ValidationError::annotationName)
        .collect(Collectors.toSet());
  }

  @Test
  void validObjectHasNoErrors() {
    ValidationResult result = Validator.validate(new User("Vera", "vera@mail.ru", 20));

    assertTrue(result.isValid());
    assertTrue(result.getErrors().isEmpty());
  }

  @Test
  void notNullDetectsViolation() {
    assertEquals(Set.of("NotNull"), annotationNames(Validator.validate(new User(null, "vera@mail.ru", 20))));
  }

  @Test
  void sizeDetectsViolation() {
    assertEquals(Set.of("Size"), annotationNames(Validator.validate(new User("A", "vera@mail.ru", 20))));
  }

  @Test
  void emailDetectsViolation() {
    assertEquals(Set.of("Email"), annotationNames(Validator.validate(new User("Vera", "invalid-email", 20))));
  }

  @Test
  void rangeDetectsViolation() {
    assertEquals(Set.of("Range"), annotationNames(Validator.validate(new User("Vera", "vera@mail.ru", 200))));
  }

  @Test
  void collectsAllViolations() {
    ValidationResult result = Validator.validate(new User("A", "invalid-email", 200));

    assertEquals(3, result.getErrors().size());
    assertEquals(Set.of("Size", "Email", "Range"), annotationNames(result));
  }

  @ParameterizedTest
  @ValueSource(strings = {"ab", "abcde"})
  void sizeAcceptsBoundaries(String value) {
    assertTrue(Validator.validate(new SizeModel(value)).isValid());
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "abcdef"})
  void sizeRejectsOutOfBounds(String value) {
    assertFalse(Validator.validate(new SizeModel(value)).isValid());
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 10})
  void rangeAcceptsBoundaries(int value) {
    assertTrue(Validator.validate(new RangeModel(value)).isValid());
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 11})
  void rangeRejectsOutOfBounds(int value) {
    assertFalse(Validator.validate(new RangeModel(value)).isValid());
  }

  @Test
  void validateNullThrowsNpe() {
    assertThrows(NullPointerException.class, () -> Validator.validate(null));
  }

  @Test
  void invalidBoundsThrowConfigurationException() {
    assertThrows(ValidationConfigurationException.class, () -> Validator.validate(new InvalidBounds()));
  }

  @Test
  void unsupportedTypeThrowsConfigurationException() {
    assertThrows(ValidationConfigurationException.class, () -> Validator.validate(new UnsupportedType()));
  }

  @Test
  void validatesPrivateAndInheritedFieldsIgnoresStatic() {
    ValidationResult result = Validator.validate(new Child());

    Set<String> fields = result.getErrors().stream()
        .map(ValidationError::fieldName)
        .collect(Collectors.toSet());
    assertEquals(2, result.getErrors().size());
    assertEquals(Set.of("parentField", "childField"), fields);
  }

  @Test
  void errorsListIsUnmodifiable() {
    ValidationResult result = Validator.validate(new User("A", "vera@mail.ru", 20));

    assertThrows(UnsupportedOperationException.class,
        () -> result.getErrors().add(new ValidationError("x", "NotNull", "msg")));
  }

}
