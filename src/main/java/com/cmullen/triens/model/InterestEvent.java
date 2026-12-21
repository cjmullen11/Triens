package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Entity
public class InterestEvent extends ScheduledEvent {

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "account_id", nullable = false, unique = true)
  private FinancialAccount account;

  @Column(nullable = false)
  private LocalDate lastInterestPeriodEnd;

  public InterestEvent(
      Recurrence recurrence, FinancialAccount account, int leadDays, boolean approved) {
    super(
        "Interest event for " + account.getName() + " account.",
        "Interest event for " + account.getName() + " account.",
        recurrence,
        null,
        leadDays,
        approved);

    LocalDate today = LocalDate.now();
    LocalDate lastRun = today;

    switch (recurrence.getRecurrenceType()) {
      case MONTHLY_LAST_OF_MONTH:
        lastRun = today.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
        break;

      case ANNUALLY:
        lastRun = today.withDayOfYear(recurrence.getDay());
        if (!lastRun.isBefore(today)) {
          lastRun = lastRun.minusYears(1);
        }
        break;

      case DAILY:
        lastRun = today.minusDays(1);
        break;

      case MONTHLY:
        lastRun = today.withDayOfMonth(recurrence.getDay());
        if (!lastRun.isBefore(today)) {
          lastRun = lastRun.minusMonths(1);
        }
        break;

      case WEEKLY:
        lastRun = today.with(TemporalAdjusters.previous(DayOfWeek.of(recurrence.getDay())));
        break;

      case NONE:
        throw new IllegalArgumentException("Interest events cannot have 'NONE' recurrence type");
      default:
        break;
    }
    super.setNextRun(lastRun);
    this.account = account;
    updateSchedulePostRun();
    lastInterestPeriodEnd = lastRun;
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
    lastInterestPeriodEnd = account.getInterestPeriod(this).end();
    super.updateSchedulePostRun();
  }
}
