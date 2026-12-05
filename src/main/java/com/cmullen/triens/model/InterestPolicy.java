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
    // Implementation for calculating interest
    return BigDecimal.ZERO;
  }
}