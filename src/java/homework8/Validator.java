package homework8;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public final class Validator {
  private static final List<Class<?>> NUMERIC_PRIMITIVES = List.of(int.class, short.class, byte.class, double.class, long.class, float.class);

  private Validator() {
  }   // утилитный класс: объекты создавать незачем

  public static ValidationResult validate(Object object) {
    if (object == null) {
      throw new NullPointerException("object must be not null");
    }

    List<ValidationError> errors = new ArrayList<>();
    Class<?> classOfObject = object.getClass();
    while (classOfObject != null && classOfObject != Object.class) {
      for (Field field : classOfObject.getDeclaredFields()) {
        if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
          continue;
        }
        if (!field.trySetAccessible()) {
          throw new ValidationConfigurationException("Cannot read field. Name: " + field.getName() + " Class: " + field.getDeclaringClass().getName());
        }
        Object value;
        try {
          value = field.get(object);
        } catch (IllegalAccessException e) {
          throw new ValidationConfigurationException("Cannot read field. Name: " + field.getName() + " Class: " + field.getDeclaringClass().getName(), e);
        }
        validateField(field, value, errors);
      }
      classOfObject = classOfObject.getSuperclass();
    }
    return new ValidationResult(errors);
  }

  private static void validateField(Field field, Object value, List<ValidationError> errors) {
    checkNotNull(field, value, errors);
    checkSize(field, value, errors);
    checkRange(field, value, errors);
    checkEmail(field, value, errors);
  }

  private static void checkSize(Field field, Object value, List<ValidationError> errors) {
    Size ann = field.getAnnotation(Size.class);
    if (ann == null) {
      return;
    }

    if (ann.min() < 0 || ann.min() > ann.max()) {
      throw new ValidationConfigurationException("@Size has invalid bounds in " + field.getName());
    }

    if (!CharSequence.class.isAssignableFrom(field.getType())) {
      throw new ValidationConfigurationException("@Size is not a String in " + field.getName());
    }

    if (value == null) {
      return;
    }

    if (((CharSequence) value).length() < ann.min() || ((CharSequence) value).length() > ann.max()) {
      errors.add(new ValidationError(field.getName(), Size.class.getSimpleName(), ann.message()));
    }
  }

  private static void checkNotNull(Field field, Object value, List<ValidationError> errors) {
    NotNull ann = field.getAnnotation(NotNull.class);
    if (ann == null) {
      return;
    }

    if (value == null) {
      errors.add(new ValidationError(field.getName(), NotNull.class.getSimpleName(), ann.message()));
    }
  }

  private static void checkRange(Field field, Object value, List<ValidationError> errors) {
    Range ann = field.getAnnotation(Range.class);
    if (ann == null) {
      return;
    }

    if (Double.isNaN(ann.min()) || Double.isNaN(ann.max()) || ann.min() > ann.max() || Double.isInfinite(ann.min()) || Double.isInfinite(ann.max())) {
      throw new ValidationConfigurationException("@Range has invalid bounds in " + field.getName());
    }

    boolean numeric = Number.class.isAssignableFrom(field.getType()) || NUMERIC_PRIMITIVES.contains(field.getType());

    if (!numeric) {
      throw new ValidationConfigurationException("@Range should be primitive or numeric class in " + field.getName());
    }

    if (value == null) {
      return;
    }

    double d = ((Number) value).doubleValue();
    if (Double.isNaN(d) || d < ann.min() || d > ann.max()) {
      errors.add(new ValidationError(field.getName(), Range.class.getSimpleName(), ann.message()));
    }
  }

  private static void checkEmail(Field field, Object value, List<ValidationError> errors) {
    Email ann = field.getAnnotation(Email.class);
    if (ann == null) {
      return;
    }

    if (!CharSequence.class.isAssignableFrom(field.getType())) {
      throw new ValidationConfigurationException("@Email is not a String in " + field.getName());
    }

    if (value == null) {
      return;
    }

    String s = value.toString();

    if (s.isBlank() || s.contains(" ") || !s.contains("@") || s.indexOf('@') == 0 || !(s.indexOf('@') == s.lastIndexOf('@')) || s.lastIndexOf('@') > s.lastIndexOf('.')){
      errors.add(new ValidationError(field.getName(), Email.class.getSimpleName(), ann.message()));
    }

  }

}
