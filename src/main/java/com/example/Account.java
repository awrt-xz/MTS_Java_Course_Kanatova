package com.example;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Account {
  public int cardNumber;
  public int pinCode;
  public BigDecimal currentBalance;
  public BankType bankType;

  public Account(int cardNumber, int pinCode, BigDecimal currentBalance, BankType bankType){
    if (cardNumber >= 10000 && cardNumber < 100000){
      this.cardNumber = cardNumber;
    }
    else {
      System.out.println("Некорректный номер карты, номер карты должен содержать 5 цифр.");
      this.cardNumber = 10000;
    }

    if (pinCode >= 100 && pinCode < 1000){
      this.pinCode = pinCode;
    }
    else {
      System.out.println("Некорректный пин-код, пин-код карты должен содержать 3 цифры.");
      this.pinCode =  100;
    }
    this.currentBalance = currentBalance.setScale(2, RoundingMode.HALF_UP);

    if (bankType == null){
      this.bankType = BankType.NEO;
    }
    else {
      this.bankType = bankType;
    }
  }

  public int getCardNumber(){
    return cardNumber;
  }

  public int getPinCode(){
    return pinCode;
  }

  public BigDecimal getCurrentBalance(){
    return currentBalance;
  }

  public BankType getBankType(){
    return bankType;
  }

  public String toString(){
    return "«" + bankType.getRussianName() + " Карта: " +
        cardNumber + ", Баланс: "
        + currentBalance.setScale(2, RoundingMode.HALF_UP) + " руб.»";
  }
}
