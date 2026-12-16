package homework3;

public abstract class Hero {
  public static final int MIN_STAT_VALUE = 1;

  private final String name;
  private final int maxHealth;
  private final int baseAttack;
  private int health;

  protected Hero(String name, int maxHealth, int baseAttack){
    if (name == null){
      this.name = "Неизвестный";
    }
    else{
      this.name = name;
    }
    this.maxHealth = Math.max(maxHealth, MIN_STAT_VALUE);
    this.baseAttack = Math.max(baseAttack, MIN_STAT_VALUE);
    this.health = this.maxHealth;
  }

  public String getName(){
    return name;
  }
  public int getMaxHealth(){
    return maxHealth;
  }
  public int getBaseAttack(){
    return baseAttack;
  }
  public int getHealth(){
    return health;
  }

  public abstract void currentState();

  public abstract void attack(Hero target);

  public abstract ActionType makeTurn(Hero target);

  public void takeDamage(int damage){
    if (damage < 0){
      System.out.println("Ошибка: Урон не может быть отрицательным.");
      return;
    }
    health = Math.max(health - damage, 0);
    if (health == 0){
      System.out.println(name + " пал в бою!");
    }
  }

  public void heal(int amount){
    if (amount < 0){
      System.out.println("Ошибка: Величина здоровья не может быть отрицательной");
      return;
    }
    health = Math.min(maxHealth, health + amount);
  }

  public boolean isAlive(){
    return health > 0;
  }


}
