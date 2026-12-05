package com.cmullen.triens.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyBalance(
    LocalDate date,
    BigDecimal generalCashBalance,
    BigDecimal unsettledGeneralCashDelta,
    BigDecimal principalCashBalance,
    BigDecimal unsettledPrincipalCashDelta,
    BigDecimal interestCashBalance,
    BigDecimal unsettledInterestCashDelta,
    BigDecimal holdingsBalance,
    BigDecimal unsettledHoldingsDelta) {

  public BigDecimal cashBalance() {
    return generalCashBalance.add(principalCashBalance).add(interestCashBalance);
  }

  public BigDecimal unsettledCashDelta() {
    return unsettledGeneralCashDelta
        .add(unsettledPrincipalCashDelta)
        .add(unsettledInterestCashDelta);
  }

  public BigDecimal totalValue() {
    return cashBalance().add(holdingsBalance);
  }

  public BigDecimal unsettledTotalDelta() {
    return unsettledCashDelta().add(unsettledHoldingsDelta);
  }
}
