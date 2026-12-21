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

  public LocalDate getInterestPeriodEnd(LocalDate postingDate) {
    return postingDate.minusDays(1);
  }

  public InterestPeriod getInterestPeriod(InterestEvent event) {
    return new InterestPeriod(
        event.getLastInterestPeriodEnd().plusDays(1), getInterestPeriodEnd(event.getNextRun()));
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