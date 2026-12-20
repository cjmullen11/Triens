package com.cmullen.triens.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import java.time.LocalDate;

@Entity
public class InterestEvent extends ScheduledEvent {

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "account_id", nullable = false, unique = true)
  private FinancialAccount account;

  private InterestPeriod lastInterestPeriod;

  public InterestEvent(
      Recurrence recurrence,
      LocalDate lastRun,
      FinancialAccount account,
      int leadDays,
      boolean approved) {
    super(
        "Interest event for " + account.getName() + " account.",
        "Interest event for " + account.getName() + " account.",
        recurrence,
        lastRun,
        leadDays,
        approved);
    this.account = account;
    super.updateSchedulePostRun();
    lastInterestPeriod = new InterestPeriod(null, lastRun);
  }

  protected InterestEvent() {
    // JPA
  }

  public FinancialAccount getAccount() {
    return account;
  }

  public InterestPeriod getLastInterestPeriod() {
    return lastInterestPeriod;
  }
}
