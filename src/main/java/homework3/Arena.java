package homework3;

public class Arena {
  private final Hero fighter1;
  private final Hero fighter2;
  private int roundCounter;

  public Arena(Hero fighter1, Hero fighter2){
    this.fighter1 = fighter1;
    this.fighter2 = fighter2;
    this.roundCounter = 0;
  }

  public void startTournament(){
    while (fighter1.isAlive() && fighter2.isAlive()){
      roundCounter = roundCounter + 1;
      System.out.println("Раунд " + roundCounter);

      int kN = 10;
      int firstFighter = (int)(Math.random() * kN) % 2 + 1;
      Hero attacker = fighter1;
      Hero defender = fighter2;
      if (firstFighter == 2){
        attacker = fighter2;
        defender = fighter1;
      }

      System.out.println("Сейчас " + attacker.getName() + " делает ход.");
      ActionType action = attacker.makeTurn(defender);
      System.out.println("Игрок " + attacker.getName() + " совершил действие: " + action.getRussianName());

      if (!defender.isAlive()){
        break;
      }
      else {
        System.out.println("Сейчас " + defender.getName() + " делает ход.");
        action = defender.makeTurn(attacker);
        System.out.println("Игрок " + defender.getName() + " совершил действие: " + action.getRussianName());
        if (!attacker.isAlive()){
          break;
        }
      }

      System.out.println("Оба героя живы.");
      System.out.println("Текущее состояние персонажей.");

      System.out.println("Игрок 1");
      fighter1.currentState();

      System.out.println("Игрок 2");
      fighter2.currentState();

      System.out.println("");
      System.out.println("");
    }

    if (fighter1.isAlive()){
      System.out.println("Победитель турнира - " + fighter1.getName());
    }
    else if (fighter2.isAlive()){
      System.out.println("Победитель турнира - " + fighter2.getName());
    }
    else{
      System.out.println("Оба героя погибли в бою!");
    }
  }
}
