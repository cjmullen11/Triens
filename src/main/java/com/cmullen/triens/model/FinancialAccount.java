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

  // based on recurrence
  public InterestPeriod getInterestPeriod(InterestEvent event) {
    LocalDate postingDate = event.getNextRun();
    LocalDate end = postingDate.minusDays(interestPolicy.getPostingDelayNumDays());
    LocalDate start = event.getLastInterestPeriod().end().plusDays(1);

    return new InterestPeriod(start, end);
  }

  protected InterestPolicy getInterestPolicy() {
    return interestPolicy;
  }

  public void setInterestPolicy(InterestPolicy interestPolicy) {
    this.interestPolicy = interestPolicy;
  }

  public LedgerEntryType getInterestEntryType() {
    return LedgerEntryType.GENERAL;
  }
}