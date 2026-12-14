package homework3;

public class Mage extends Hero implements Restable, Castable {
  private final int maxMana;
  private int mana;

  public Mage(String name, int maxHealth, int baseAttack, int maxMana){
    super(name, maxHealth, baseAttack);
    this.maxMana = Math.max(maxMana, MIN_STAT_VALUE);
    this.mana = this.maxMana;
  }

  public int getMaxMana(){
    return maxMana;
  }

  public int getMana(){
    return mana;
  }

  @Override
  public void currentState(){
    System.out.println("Имя: " + getName() + " Тип героя: Mage" + " Здоровье: " + getHealth() +
        " Максимальное здоровье: " + getMaxHealth() + " Мана: " + getMana() + " Максимальное значение маны: " + getMaxMana());
  }


  @Override
  public void attack(Hero target){
    if (mana >= 10){
      int damage = getBaseAttack() * 2;
      target.takeDamage(damage);
      mana = mana - 10;
      System.out.println("Маг выстреливает заклинанием и наносит урон " + damage);
      System.out.println("В результате использования магического выстрела маг теряет 10 единиц маны.");
      System.out.println("Текущая величина маны " + getName() + " - " + getMana());
    }
    else {
      int damage = getBaseAttack() / 2;
      target.takeDamage(damage);
      mana = Math.min(mana + 5, maxMana);
      System.out.println("Маг наносит ударом посохом урон " + damage);
      System.out.println("В результате удара посохом маг восстанавливает здоровье.");
      System.out.println("Текущая величина маны " + getName() + " составляет " + getMana());
    }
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
  public boolean canCast(){
    return mana >= 25;
  }

  @Override
  public void castSpecialSkill(Hero target) {
    if (canCast()) {
      int damage = getBaseAttack() * 3;
      target.takeDamage(damage);
      mana -= 25;
      System.out.println("Маг " + getName() + " использовал заклинание Огненная глыба и нанес врагу " + damage + " единиц урона.");
      System.out.println("В результате использования заклинания величина маны мага уменьшилась на 25 единиц.");
      System.out.println("Текущая величина маны мага " + getName() + " - " + getMana());
    }
    else {
      System.out.println("Ошибка: Недостаточно маны для совершения заклинания.");
      return;
    }
  }

  @Override
  public boolean needsRest(){
    return (mana == 0) || (100 * getHealth() < 30 * getMaxHealth());
  }

  @Override
  public void rest(){
    mana = getMaxMana();
    heal(getBaseAttack());
    System.out.println("Маг " + getName() + " полностью восстанавливает ману до значения " + getMaxMana());
    System.out.println("Текущая величина маны мага " + getName() + " - " + getMana());
    System.out.println("Маг " + getName() + " восстанавливает " + getBaseAttack() + " единиц здоровья.");
    System.out.println("Текущая величина здоровья мага " + getName() + " - " + getHealth());
  }
}
