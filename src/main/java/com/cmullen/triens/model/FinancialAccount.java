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
  public InterestPeriod getInterestPeriod(LocalDate postingDate, Recurrence recurrence) {
    LocalDate end = postingDate.minusDays(interestPolicy.getPostingDelayNumDays());

    LocalDate start =
        switch (recurrence) {
          case DAILY -> end;
          case WEEKLY -> end.minusWeeks(1).plusDays(1);
          case BIWEEKLY -> end.minusWeeks(2).plusDays(1);
          case MONTHLY -> end.minusMonths(1).plusDays(1);
          case QUARTERLY -> end.minusMonths(3).plusDays(1);
          case ANNUALLY -> end.minusYears(1).plusDays(1);
          case MONTHLY_LAST_OF_MONTH -> end.withDayOfMonth(1);
          case NONE ->
              throw new IllegalStateException(
                  "Cannot calculate an interest period without recurrence");
        };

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