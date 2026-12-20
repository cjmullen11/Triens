package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Recurrence {
  @Column(nullable = false)
  private int day;

  @Column(nullable = false)
  private RecurrenceType recurrenceType;

  public Recurrence(int day, RecurrenceType recurrenceType) {
    this.day = day;
    this.recurrenceType = recurrenceType;

    if (day < 1 || day >= 28) {
      throw new IllegalArgumentException("Day must bee between 1 and 28");
    }
  }

  public Recurrence(RecurrenceType recurrenceType) {
    this.day = -1;
    this.recurrenceType = recurrenceType;

    if (recurrenceType != RecurrenceType.MONTHLY_LAST_OF_MONTH) {
      throw new IllegalArgumentException("Day must be provided");
    }
  }

  public int getDay() {
    return day;
  }

  public RecurrenceType getRecurrenceType() {
    return recurrenceType;
  }
}
