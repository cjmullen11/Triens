package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class ScheduledEvent {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  private String description;

  @Column(nullable = false)
  private String name;

  private LocalDate nextRun;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Recurrence recurrence;

  @Column(nullable = false)
  private boolean active;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  @Column(nullable = false)
  private boolean approved;

  // last run of this scheduled event (creating a PROPOSED transaction),
  // not the last time the transaction actually occured.
  private LocalDate lastRun;

  private Instant cancelledAt;

  private int leadDays;

  @PrePersist
  protected void onCreate() {
    createdAt = Instant.now();
    updatedAt = createdAt;
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = Instant.now();
  }

  protected ScheduledEvent() {
    // JPA
  }

  public ScheduledEvent(
      String name,
      String description,
      Recurrence recurrence,
      LocalDate nextRun,
      int leadDays,
      boolean approved) {
    this.name = name;
    this.description = description;
    this.recurrence = recurrence;
    this.nextRun = nextRun;
    this.leadDays = leadDays;
    this.approved = approved;
    active = true;
  }

  // the last time this scheduled event ran, not necessarily that its corresponding transaction
  // occured.
  public LocalDate getLastRun() {
    return lastRun;
  }

  public String getDescription() {
    return description;
  }

  public void cancel() {
    if (cancelledAt != null) {
      throw new IllegalStateException("Transaction is already: cancelled");
    }
    active = false;
    cancelledAt = Instant.now();
  }

  public Recurrence getRecurrence() {
    return recurrence;
  }

  public LocalDate getNextRun() {
    return nextRun;
  }

  public void setNextRun(LocalDate next) {
    lastRun = nextRun;
    nextRun = next;
  }

  public int getLeadDays() {
    return leadDays;
  }

  public void deactivate() {
    active = false;
  }

  public void activate() {
    if (cancelledAt != null) {
      throw new IllegalStateException("Cannot activate a cancelled event");
    }

    active = true;
  }

  public UUID getId() {
    return id;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setRecurrence(Recurrence recurrence) {
    this.recurrence = recurrence;
  }

  public void setLeadDays(int leadDays) {
    this.leadDays = leadDays;
  }

  public void updateSchedulePostRun() {
    lastRun = nextRun;

    switch (recurrence) {
      case ANNUALLY:
        nextRun = nextRun.plusYears(1);
        break;
      case BIWEEKLY:
        nextRun = nextRun.plusWeeks(2);
        break;
      case DAILY:
        nextRun = nextRun.plusDays(1);
        break;
      case MONTHLY:
        nextRun = nextRun.plusMonths(1);
        break;
      case MONTHLY_LAST_OF_MONTH:
        nextRun = nextRun.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
        break;
      case NONE:
        nextRun = null;
        deactivate();
        break;
      case QUARTERLY:
        nextRun = nextRun.plusMonths(3);
        break;
      case WEEKLY:
        nextRun = nextRun.plusWeeks(1);
        break;
      default:
        throw new IllegalStateException("unsupported recurrence");
    }
  }

  public boolean isApproved() {
    return approved;
  }
}
