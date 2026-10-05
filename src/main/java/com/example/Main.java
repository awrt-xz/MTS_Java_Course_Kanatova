package com.example;

import java.util.Scanner;
import java.math.BigDecimal;
import java.util.Locale;

public class Main {
  public static void main(String[] args){
    System.out.println("Добрый день!");
    Scanner scn = new Scanner(System.in).useLocale(Locale.US);;
    System.out.println("Введите номер карты (5 цифр).");
    if (!(scn.hasNextInt())){
      System.out.println("Ошибка: номер карты должен быть целым числом из 5 цифр");
      return;
    }
    int cardNumber = scn.nextInt();
    System.out.println("Введите пин-код (3 цифры)");
    if (!(scn.hasNextInt())){
      System.out.println("Ошибка: пин-код должен быть целым числом из 3 цифр");
      return;
    }
    int pinCode = scn.nextInt();
    Account user1 = new Account(12345,999,new BigDecimal("10000.00"),BankType.AUM);
    if (cardNumber != user1.getCardNumber() || pinCode != user1.getPinCode()){
      System.out.println("Ошибка доступа");
      return;
    }

    CashMachine example1 = new CashMachine();
    System.out.println("Введите сумму для внесения");
    if (!(scn.hasNextBigDecimal())){
      System.out.println("Ошибка: Сумма должна представлять из себя число с 2 знаками после запятой");
      return;
    }
    BigDecimal sumDeposit = scn.nextBigDecimal();

    user1.currentBalance = example1.deposit(user1.currentBalance, sumDeposit);
    System.out.println("Текущий баланс пользователя - " + user1.currentBalance + " руб.");

    System.out.println("Введите сумму для снятия");
    if (!(scn.hasNextBigDecimal())){
      System.out.println("Ошибка: Сумма должна представлять из себя число с 2 знаками после запятой");
      return;
    }
    BigDecimal sumWithdraw = scn.nextBigDecimal();

    user1.currentBalance = example1.withdraw(user1.currentBalance, sumWithdraw, user1.bankType);
    System.out.println("Текущий баланс пользователя - " + user1.currentBalance + " руб.");
  }
}