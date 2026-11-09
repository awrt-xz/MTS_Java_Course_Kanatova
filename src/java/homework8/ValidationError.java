package homework8;

public record ValidationError(String fieldName, String annotationName, String message) {}