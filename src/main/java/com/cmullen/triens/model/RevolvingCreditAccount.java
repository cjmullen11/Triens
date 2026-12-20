package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;

@Entity
public class RevolvingCreditAccount extends FinancialAccount {

  @Column(nullable = false)
  private BigDecimal creditLimit;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "default_payment_account_id")
  private BankAccount defaultPaymentAccount;

  @Column(nullable = false)
  private int statementClosingDay;

  @Column(nullable = false)
  private int statementDueDay;

  protected RevolvingCreditAccount() {
    // JPA
  }

  public RevolvingCreditAccount(
      String name,
      String description,
      InterestPolicy interestPolicy,
      BigDecimal creditLimit,
      BankAccount defaultPaymentAccount,
      int statementClosingDay,
      int statementDueDay) {
    if (creditLimit.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Invalid credit limit");
    }

    if (statementClosingDay < 1 || statementClosingDay > 31) {
      throw new IllegalArgumentException("Invalid statement closing day");
    }

    if (statementDueDay < 1 || statementDueDay > 31) {
      throw new IllegalArgumentException("Invalid statement due day");
    }

    setName(name);
    setDescription(description);
    setInterestPolicy(interestPolicy);
    this.creditLimit = creditLimit;
    this.defaultPaymentAccount = defaultPaymentAccount;
    this.statementClosingDay = statementClosingDay;
    this.statementDueDay = statementDueDay;
    setActive();
  }

  public BigDecimal getAvailableCredit(BigDecimal balance) {
    return creditLimit.add(balance);
  }

  public BigDecimal getUtilization(BigDecimal balance) {
    return balance.negate().divide(creditLimit, MathContext.DECIMAL64);
  }

  @Override
  public boolean acceptsLedgerEntryType(LedgerEntryType type) {
    return type == LedgerEntryType.PRINCIPAL || type == LedgerEntryType.INTEREST;
  }

  @Override
  public InterestPeriod getInterestPeriod(InterestEvent event) {
    LocalDate postingDate = event.getNextRun();
    LocalDate end = getStatementClosingDate(postingDate);

    if (end.isAfter(postingDate)) {
      end = getStatementClosingDate(postingDate.minusMonths(1));
    }

    LocalDate start = getStatementClosingDate(end.minusMonths(1)).plusDays(1);

    return new InterestPeriod(start, end);
  }

  private LocalDate getStatementClosingDate(LocalDate date) {
    return date.withDayOfMonth(Math.min(statementClosingDay, date.lengthOfMonth()));
  }

  public boolean isGracePeriodEligible(
      DailyBalance closingDailyBalance, List<TransactionEntry> entriesSinceClose) {
    BigDecimal paymentTotal = BigDecimal.ZERO;
    for (TransactionEntry t : entriesSinceClose) {
      BigDecimal amount = ((LedgerEntry) t).getAmount();
      if (amount.compareTo(BigDecimal.ZERO) > 0) {
        paymentTotal = paymentTotal.add(amount);
      }
    }

    BigDecimal amountDue = closingDailyBalance.cashBalance().negate().max(BigDecimal.ZERO);

    return paymentTotal.compareTo(amountDue) >= 0;
  }

  public int getStatementClosingDate() {
    return statementClosingDay;
  }

  public int getStatementDueDate() {
    return statementDueDay;
  }

  @Override
  public LedgerEntryType getInterestEntryType() {
    return LedgerEntryType.INTEREST;
  }

  public LocalDate getPaymentDueDate(LocalDate statementClose) {
    LocalDate dueDate =
        statementClose.withDayOfMonth(Math.min(statementDueDay, statementClose.lengthOfMonth()));

    if (!dueDate.isAfter(statementClose)) {
      LocalDate nextMonth = statementClose.plusMonths(1);

      dueDate = nextMonth.withDayOfMonth(Math.min(statementDueDay, nextMonth.lengthOfMonth()));
    }

    return dueDate;
  }

  public BigDecimal getCreditLimit() {
    return creditLimit;
  }

  public void setCreditLimit(BigDecimal creditLimit) {
    if (creditLimit == null || creditLimit.signum() < 0) {
      throw new IllegalArgumentException("invalid credit limit");
    }
    this.creditLimit = creditLimit;
  }

  public BankAccount getDefaultPaymentAccount() {
    return defaultPaymentAccount;
  }

  public void setDefaultPaymentAccount(BankAccount defaultPaymentAccount) {
    this.defaultPaymentAccount = defaultPaymentAccount;
  }

  public int getStatementClosingDay() {
    return statementClosingDay;
  }

  public void setStatementClosingDay(int day) {
    if (day < 1 || day > 31) {
      throw new IllegalArgumentException("Invalid statement closing day");
    }

    statementClosingDay = day;
  }

  public int getStatementDueDay() {
    return statementDueDay;
  }

  public void setStatementDueDay(int day) {
    if (day < 1 || day > 31) {
      throw new IllegalArgumentException("Invalid statement closing day");
    }
    this.statementDueDay = day;
  }
}