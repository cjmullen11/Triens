package com.cmullen.triens.model;

import com.cmullen.triens.dto.CreateTransactionEntryRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDate;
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
      boolean approved,
      LocalDate today) {

    super(name, description, recurrence, recurrence.firstOnOrAfter(today), leadDays, approved);

    this.type = type;
    this.entryTemplates = entries;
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
