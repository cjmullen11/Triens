package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class BankAccount extends FinancialAccount {

  @Column(precision = 19, scale = 2)
  private BigDecimal overdraftLimit;

  public BankAccount(
      String name, String description, BigDecimal overdraftLimit, InterestPolicy interestPolicy) {
    setName(name);
    setDescription(description);
    this.overdraftLimit = overdraftLimit;
    setInterestPolicy(interestPolicy);
    setActive();
  }

  protected BankAccount() {
    // JPA
  }

  public BigDecimal getOverdraftLimit() {
    return overdraftLimit;
  }

  public void setOverdraftLimit(BigDecimal overdraftLimit) {
    this.overdraftLimit = overdraftLimit;
  }
}