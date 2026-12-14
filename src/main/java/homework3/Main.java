package homework3;

import java.util.Scanner;

public class Main {

  public static Hero makeNewHero(Scanner scn){
    System.out.println("Введи 1, если персонаж будет воином, 2, если персонаж будет магом.");
    if (!scn.hasNextInt()){
      System.out.println("Ошибка: Тип героя - целое число.");
      System.exit(0);
    }
    int heroType = scn.nextInt();
    if (heroType != 1 && heroType != 2){
      System.out.println("Ошибка: Тип героя - число 1 или 2.");
      System.exit(0);
    }
    System.out.println("Придумайте имя персонажа.");
    if (!scn.hasNext()){
      System.out.println("Ошибка: Имя героя - строка.");
      System.exit(0);
    }
    String name = scn.next();
    System.out.println("Введите максимальное здоровье персонажа в течение всей игры.");
    if (!scn.hasNextInt()){
      System.out.println("Ошибка: Максимальное здоровье персонажа - целое число.");
      System.exit(0);
    }
    int maxHealth = scn.nextInt();
    System.out.println("Введите величину базовой аттаки персонажа.");
    if (!scn.hasNextInt()){
      System.out.println("Ошибка: Величина базовой аттаки персонажа - целое число.");
      System.exit(0);
    }
    int baseAttack = scn.nextInt();
    if (heroType == 1){
      System.out.println("Введите величину брони вашего воина.");
      if (!scn.hasNextInt()){
        System.out.println("Ошибка: Величина брони персонажа - целое число.");
        System.exit(0);
      }
      int armor = scn.nextInt();
      System.out.println("Ваш воин создан!");
      return new Warrior(name, maxHealth, baseAttack, armor);
    }
    else {
      System.out.println("Введите значение максимальной маны вашего мага.");
      if (!scn.hasNextInt()){
        System.out.println("Ошибка: Максимальная мана мага - целое число.");
        System.exit(0);
      }
      int maxMana = scn.nextInt();
      System.out.println("Ваш маг создан!");
      return new Mage(name, maxHealth, baseAttack, maxMana);
    }
  }

  public static void main(String[] args){
    Scanner scn = new Scanner(System.in);
    System.out.println("Добро пожаловать в Арену Героев!");
    System.out.println("Создай персонажа 1.");
    Hero fighter1 = makeNewHero(scn);
    System.out.println("");
    System.out.println("Теперь создай персонажа 2.");
    Hero fighter2 = makeNewHero(scn);
    System.out.println("");

    System.out.println("Пора начать величайшее сражение в истории человечества!");
    Arena fight = new Arena(fighter1, fighter2);
    System.out.println("Запускаю симуляцию битвы.");
    fight.startTournament();
  }
}
