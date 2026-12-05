package com.cmullen.triens.model;

import java.math.BigDecimal;
import java.util.List;

public class InterestPolicy {

  private InterestType interestType;
  private BigDecimal annualRate;

  protected InterestPolicy(InterestType interestType, BigDecimal annualRate) {
    this.interestType = interestType;
    this.annualRate = annualRate;
  }

  public BigDecimal calculateInterest(List<DailyBalance> dailyBalances) {

    switch (interestType) {
      case COMPOUND:
        return calculateCompoundInterest(dailyBalances);
      case NONE:
        return BigDecimal.ZERO;
      case SIMPLE:
        return calculateSimpleInterest(dailyBalances);
      default:
        break;
        // TODO err handle
    }
  }

  private BigDecimal calculateCompoundInterest(List<DailyBalance> dailyBalances) {
    return null;
  }

  private BigDecimal calculateSimpleInterest(List<DailyBalance> dailyBalances) {
    return null;
  }
}