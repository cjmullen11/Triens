package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class Recurrence {
  @Column(nullable = false)
  private int day;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private RecurrenceType recurrenceType;

  public Recurrence(int day, RecurrenceType recurrenceType) {
    this.day = day;
    this.recurrenceType = recurrenceType;

    if (recurrenceType == RecurrenceType.MONTHLY && (day < 1 || day > 28)) {
      throw new IllegalArgumentException("For monthy reccurrence, day must be between 1 and 28");
    } else if (recurrenceType == RecurrenceType.DAILY && day != -1) {
      throw new IllegalArgumentException("For Daily reccurrence, no day can be provided");
    } else if (recurrenceType == RecurrenceType.WEEKLY && (day < 0 || day > 7)) {
      throw new IllegalArgumentException("For weekly reccurrence, day must be between 1 and 7");
    } else if (recurrenceType == RecurrenceType.ANNUALLY && (day < 0 || day > 365)) {
      throw new IllegalArgumentException("For annual reccurrence, day must be between 1 and 365");
    } else if (recurrenceType == RecurrenceType.MONTHLY_LAST_OF_MONTH && day != -1) {
      throw new IllegalArgumentException("For monthy last of month, no day can be provided");
    } else if (recurrenceType == RecurrenceType.NONE && day != -1) {
      throw new IllegalArgumentException("For no recurrence, no day can be provided");
    } else {
      throw new IllegalArgumentException("Unsupported recurrence type");
    }
  }

  public Recurrence(RecurrenceType recurrenceType) {
    this.day = -1;
    this.recurrenceType = recurrenceType;

    if (recurrenceType != RecurrenceType.MONTHLY_LAST_OF_MONTH
        && recurrenceType != RecurrenceType.DAILY) {
      throw new IllegalArgumentException("Day must be provided");
    }
  }

  protected Recurrence() {
    // JPA
  }

  public int getDay() {
    return day;
  }

  public RecurrenceType getRecurrenceType() {
    return recurrenceType;
  }
}
