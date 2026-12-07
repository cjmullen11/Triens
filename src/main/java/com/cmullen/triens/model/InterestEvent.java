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

  public InterestEvent(
      Recurrence recurrence, LocalDate nextRun, FinancialAccount account, int leadDays) {
    super(
        "Interest event for " + account.getName() + " account.",
        "Interest event for " + account.getName() + " account.",
        recurrence,
        nextRun,
        leadDays);
    this.account = account;
  }

  protected InterestEvent() {
    // JPA
  }

  public FinancialAccount getAccount() {
    return account;
  }
}
