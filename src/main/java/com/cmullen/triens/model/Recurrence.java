package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Embeddable
public class Recurrence {
  @Column(nullable = false)
  private int day;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private RecurrenceType recurrenceType;

  public Recurrence(int day, RecurrenceType recurrenceType) {
    if (recurrenceType == null) {
      throw new IllegalArgumentException("Recurrence type is required");
    }

    boolean valid =
        switch (recurrenceType) {
          case MONTHLY -> day >= 1 && day <= 28;
          case WEEKLY -> day >= 1 && day <= 7;
          case ANNUALLY -> day >= 1 && day <= 365;
          case DAILY, MONTHLY_LAST_OF_MONTH, NONE -> day == -1;
        };

    if (!valid) {
      throw new IllegalArgumentException("Invalid recurrence day");
    }

    this.day = day;
    this.recurrenceType = recurrenceType;
  }

  public Recurrence(RecurrenceType recurrenceType) {
    this(-1, recurrenceType);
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

  public LocalDate firstOnOrAfter(LocalDate date) {
    return switch (recurrenceType) {
      case DAILY -> date;

      case WEEKLY -> date.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(day)));

      case MONTHLY -> {
        LocalDate candidate = date.withDayOfMonth(day);

        yield candidate.isBefore(date) ? candidate.plusMonths(1) : candidate;
      }

      case MONTHLY_LAST_OF_MONTH -> date.with(TemporalAdjusters.lastDayOfMonth());

      case ANNUALLY -> {
        LocalDate candidate = date.withDayOfYear(day);

        yield candidate.isBefore(date) ? date.plusYears(1).withDayOfYear(day) : candidate;
      }

      case NONE -> throw new IllegalStateException("No recurring occurrence");
    };
  }

  public LocalDate nextAfter(LocalDate date) {
    return firstOnOrAfter(date.plusDays(1));
  }

  public LocalDate previousBefore(LocalDate date) {
    return switch (recurrenceType) {
      case DAILY -> date.minusDays(1);

      case WEEKLY -> date.with(TemporalAdjusters.previous(DayOfWeek.of(day)));

      case MONTHLY -> {
        LocalDate candidate = date.withDayOfMonth(day);

        yield candidate.isBefore(date) ? candidate : candidate.minusMonths(1);
      }

      case MONTHLY_LAST_OF_MONTH -> date.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth());

      case ANNUALLY -> {
        LocalDate candidate = date.withDayOfYear(day);

        yield candidate.isBefore(date) ? candidate : date.minusYears(1).withDayOfYear(day);
      }

      case NONE -> throw new IllegalStateException("No previous occurrence");
    };
  }
}
