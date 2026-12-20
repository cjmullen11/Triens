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

  // int # of days between statement/period closing an payment due date.
  @Column(nullable = false)
  private int statementToPaymentDelta;

  protected RevolvingCreditAccount() {
    // JPA
  }

  public RevolvingCreditAccount(
      String name,
      String description,
      InterestPolicy interestPolicy,
      BigDecimal creditLimit,
      BankAccount defaultPaymentAccount,
      int statementToPaymentDelta) {
    if (creditLimit.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Invalid credit limit");
    }

    if (statementToPaymentDelta < 0 || statementToPaymentDelta > 28) {
      throw new IllegalArgumentException(
          "Invalid statement to payment delta, must be 0 to 28 days");
    }

    setName(name);
    setDescription(description);
    setInterestPolicy(interestPolicy);
    this.creditLimit = creditLimit;
    this.defaultPaymentAccount = defaultPaymentAccount;
    this.statementToPaymentDelta = statementToPaymentDelta;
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
    LocalDate end = getStatementClosingDate(event);
    LocalDate start = event.getLastInterestPeriod().end().plusDays(1);

    return new InterestPeriod(start, end);
  }

  private LocalDate getStatementClosingDate(InterestEvent event) {
    LocalDate postingDate = event.getNextRun();
    return postingDate.minusDays(statementToPaymentDelta);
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

  @Override
  public LedgerEntryType getInterestEntryType() {
    return LedgerEntryType.INTEREST;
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

  public void setStatementToPaymentDelta(int statementToPaymentDelta) {
    this.statementToPaymentDelta = statementToPaymentDelta;
  }
}