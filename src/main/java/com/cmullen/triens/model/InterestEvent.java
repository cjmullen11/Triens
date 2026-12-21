package com.cmullen.triens.model;

import jakarta.persistence.Column;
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

  @Column(nullable = false)
  private LocalDate lastInterestPeriodEnd;

  public InterestEvent(
      Recurrence recurrence,
      FinancialAccount account,
      int leadDays,
      boolean approved,
      LocalDate today) {

    super(
        "Interest event for " + account.getName() + " account.",
        "Interest event for " + account.getName() + " account.",
        recurrence,
        recurrence.firstOnOrAfter(today),
        leadDays,
        approved);

    this.account = account;

    LocalDate previousPostingDate = recurrence.previousBefore(getNextRun());

    lastInterestPeriodEnd = account.getInterestPeriodEnd(previousPostingDate);
  }

  protected InterestEvent() {
    // JPA
  }

  public FinancialAccount getAccount() {
    return account;
  }

  public LocalDate getLastInterestPeriodEnd() {
    return lastInterestPeriodEnd;
  }

  @Override
  public void updateSchedulePostRun() {
    lastInterestPeriodEnd = account.getInterestPeriodEnd(getNextRun());

    super.updateSchedulePostRun();
  }
}
