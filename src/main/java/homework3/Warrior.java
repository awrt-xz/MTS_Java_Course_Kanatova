package homework3;

public class Warrior extends Hero implements Castable, Restable {
  private final int armor;

  public Warrior(String name, int maxHealth, int baseAttack, int armor){
    super(name, maxHealth, baseAttack);
    this.armor = Math.max(armor, MIN_STAT_VALUE);
  }

  public int getArmor(){
    return armor;
  }

  @Override
  public void takeDamage(int damage){
    int finalDamage = Math.max(1, damage - armor);
    super.takeDamage(finalDamage);
  }

  @Override
  public void attack(Hero target){
    int damage = getBaseAttack();
    target.takeDamage(damage);
    System.out.println("Нанесен урон величиной " + damage);
  }

  @Override
  public ActionType makeTurn(Hero target){
    if (canCast()){
      castSpecialSkill(target);
      return ActionType.SPECIAL_SKILL;
    }
    else if (needsRest()) {
      rest();
      return ActionType.REST;
    }
    else {
      attack(target);
      return ActionType.BASE_ATTACK;
    }
  }

  @Override
  public void currentState(){
    System.out.println("Имя: " + getName() + " Тип героя: Warrior" + " Здоровье: " + getHealth() + " Максимальное здоровье: " + getMaxHealth() + " Броня: " + getArmor());
  }

  @Override
  public boolean canCast(){
    return 2 * getHealth() < getMaxHealth();
  }

  @Override
  public void castSpecialSkill(Hero target){
    if (!canCast()){
      System.out.println("Воин попытался ударить щитом, но потерял равновесие!");
      return;
    }
    int damage = getBaseAttack() + 2 * armor;
    target.takeDamage(damage);
    System.out.println("Воин наносит удар щитом " + damage);
  }

  @Override
  public boolean needsRest(){
    return 100 * getHealth() < 15 * getMaxHealth();
  }

  @Override
  public void rest(){
    heal(armor * 2);
    System.out.println("Воин " + getName() + " использует второе дыхание. Восстановление здоровья: увеличение на " + armor * 2);
  }
}
