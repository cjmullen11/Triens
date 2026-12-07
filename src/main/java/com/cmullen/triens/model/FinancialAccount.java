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
  public InterestPeriod getInterestPeriod(LocalDate postingDate) {
    LocalDate end = postingDate.minusDays(interestPolicy.getPostingDelayNumDays());
    LocalDate start = end;

    switch (interestPolicy.getRecurrence()) {
      case ANNUALLY:
        start = start.minusYears(1);
        break;
      case BIWEEKLY:
        start = start.minusWeeks(2);
        break;
      case DAILY:
        start = start.minusDays(1);
        break;
      case MONTHLY_LAST_OF_MONTH:
        start = start.withDayOfMonth(1);
        break;
      case MONTHLY:
        start = start.minusMonths(1);
        break;
      case NONE:
        throw new IllegalStateException("cannot get interest period for a non recurring event");
      case QUARTERLY:
        start = start.minusMonths(3);
        break;
      case WEEKLY:
        start = start.minusWeeks(1);
        break;
      default:
        throw new IllegalStateException("Unsupport recurrence");
    }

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