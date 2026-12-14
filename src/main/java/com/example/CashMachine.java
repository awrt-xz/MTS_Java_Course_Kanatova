package com.example;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CashMachine implements WithdrawalOperations, DepositOperations {
  @Override
  public BigDecimal deposit(BigDecimal currentBalance, BigDecimal sumDeposit){
    if (currentBalance == null){
      return BigDecimal.ZERO;
    }
    if (sumDeposit == null || sumDeposit.compareTo(BigDecimal.ZERO) <= 0){
      return currentBalance;
    }
    currentBalance = currentBalance.add(sumDeposit);
    return currentBalance.setScale(2, RoundingMode.HALF_UP);
  }

  @Override
  public BigDecimal withdraw(BigDecimal currentBalance, BigDecimal sum, BankType bankType){
    if (currentBalance == null){
      return BigDecimal.ZERO;
    }
    if (sum == null || sum.compareTo(BigDecimal.ZERO) <= 0){
      System.out.println("Сумма для снятия не введена.");
      return currentBalance.setScale(2, RoundingMode.HALF_UP);
    }
    BigDecimal commission = applyCommission(sum, bankType);
    if (commission.add(sum).compareTo(currentBalance) > 0){
      System.out.println("На счете недостаточно средств для снятия.");
      return currentBalance.setScale(2, RoundingMode.HALF_UP);
    }
    currentBalance = currentBalance.subtract(commission.add(sum));
    return currentBalance.setScale(2, RoundingMode.HALF_UP);
  }
}
