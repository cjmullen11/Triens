package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

@Embeddable
public class InterestPolicy {

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private InterestType interestType;

  @Column(nullable = false, precision = 10, scale = 6)
  private BigDecimal annualRate;

  private Recurrence recurrence;

  private int postingDelayNumDays;

  protected InterestPolicy() {
    // JPA
  }

  public InterestPolicy(
      InterestType interestType,
      BigDecimal annualRate,
      Recurrence recurrence,
      int postingDelayNumDays) {
    this.interestType = interestType;
    this.annualRate = annualRate;
    this.recurrence = recurrence;
    this.postingDelayNumDays = postingDelayNumDays;
  }

  public InterestType getInterestType() {
    return interestType;
  }

  public void setInterestType(InterestType interestType) {
    this.interestType = interestType;
  }

  public BigDecimal getAnnualRate() {
    return annualRate;
  }

  public void setAnnualRate(BigDecimal annualRate) {
    this.annualRate = annualRate;
  }

  public Recurrence getRecurrence() {
    return recurrence;
  }

  public void setRecurrence(Recurrence recurrence) {
    this.recurrence = recurrence;
  }

  public int getPostingDelayNumDays() {
    return postingDelayNumDays;
  }

  public void setPostingDelayNumDays(int postingDelayNumDays) {
    this.postingDelayNumDays = postingDelayNumDays;
  }

  public BigDecimal calculateInterest(List<DailyBalance> dailyBalances) {
    return switch (interestType) {
      case DAILY_COMPOUNDING -> calculateDailyCompoundingInterest(dailyBalances);
      case MONTHLY_COMPOUNDING -> calculateMonthlyCompoundingInterest(dailyBalances);
      case SIMPLE -> calculateSimpleInterest(dailyBalances);
      case NONE -> BigDecimal.ZERO;
    };
  }

  private BigDecimal calculateDailyCompoundingInterest(List<DailyBalance> dailyBalances) {
    BigDecimal interest = BigDecimal.ZERO;
    BigDecimal dailyRate = getDailyRate();

    for (DailyBalance db : dailyBalances) {
      BigDecimal interestBearingBalance = db.cashBalance().add(interest);

      interest =
          interest.add(
              interestBearingBalance.multiply(dailyRate, MathContext.DECIMAL128),
              MathContext.DECIMAL128);
    }

    return interest;
  }

  private BigDecimal calculateSimpleInterest(List<DailyBalance> dailyBalances) {
    BigDecimal interest = BigDecimal.ZERO;
    BigDecimal dailyRate = getDailyRate();

    for (DailyBalance db : dailyBalances) {
      interest =
          interest.add(
              db.principalCashBalance().multiply(dailyRate, MathContext.DECIMAL128),
              MathContext.DECIMAL128);
    }
    return interest;
  }

  private BigDecimal calculateMonthlyCompoundingInterest(List<DailyBalance> dailyBalances) {
    BigDecimal interest = BigDecimal.ZERO;
    BigDecimal dailyRate = getDailyRate();

    for (DailyBalance db : dailyBalances) {
      interest =
          interest.add(
              db.cashBalance().multiply(dailyRate, MathContext.DECIMAL128), MathContext.DECIMAL128);
    }
    return interest;
  }

  private BigDecimal getDailyRate() {
    return annualRate.divide(BigDecimal.valueOf(365), MathContext.DECIMAL128);
  }
}