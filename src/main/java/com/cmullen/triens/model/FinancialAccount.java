package com.cmullen.triens.model;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
public abstract class FinancialAccount extends LedgerAccount {
  @Embedded private InterestPolicy interestPolicy;

  public BigDecimal calculateInterest(List<DailyBalance> dailyBalances) {
    return interestPolicy.calculateInterest(dailyBalances);
  }

  // just monthly by default
  public InterestPeriod getInterestPeriod(LocalDate postingDate) {
    LocalDate end = postingDate;

    if (postingDate.getDayOfMonth() != postingDate.lengthOfMonth()) {
      end = postingDate.withDayOfMonth(1).minusDays(1);
    }

    return new InterestPeriod(end.withDayOfMonth(1), end);
  }

  protected InterestPolicy getInterestPolicy() {
    return interestPolicy;
  }

  protected void setInterestPolicy(InterestPolicy interestPolicy) {
    this.interestPolicy = interestPolicy;
  }

  public LedgerEntryType getInterestEntryType() {
    return LedgerEntryType.GENERAL;
  }
}