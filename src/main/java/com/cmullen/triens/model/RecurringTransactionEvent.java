package com.cmullen.triens.model;

import com.cmullen.triens.dto.CreateTransactionEntryRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
public class RecurringTransactionEvent extends ScheduledEvent {
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TransactionType type;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb", nullable = false)
  private List<CreateTransactionEntryRequest> entryTemplates;

  public RecurringTransactionEvent(
      String description,
      TransactionType type,
      List<CreateTransactionEntryRequest> entries,
      Recurrence recurrence,
      String name,
      int leadDays,
      boolean approved) {
    super(name, description, recurrence, null, leadDays, approved);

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
    this.type = type;
    entryTemplates = entries;
  }

  protected RecurringTransactionEvent() {
    // JPA
  }

  public TransactionType getType() {
    return type;
  }

  public List<CreateTransactionEntryRequest> getEntryRequests() {
    return entryTemplates;
  }
}
