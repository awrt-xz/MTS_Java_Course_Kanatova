package homework3;

public enum ActionType {
  BASE_ATTACK("Базовая атака"),
  SPECIAL_SKILL("Применение особого умения или магии"),
  REST("Пропуск хода ради восстановления сил");

  private final String russianName;

  ActionType(String russianName){
    this.russianName = russianName;
  }

  public String getRussianName() {
    return russianName;
  }
}
