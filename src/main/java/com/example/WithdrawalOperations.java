package com.example;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface WithdrawalOperations {
  BigDecimal withdraw(BigDecimal currentBalance, BigDecimal sum, BankType bankType);

  default BigDecimal applyCommission(BigDecimal sum, BankType bankType){
    if (sum == null || bankType == null){
      return BigDecimal.ZERO;
    }
    return bankType.getCommission().multiply(sum).setScale(2, RoundingMode.HALF_UP);
  }
}
