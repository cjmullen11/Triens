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

    if (interestPolicy.getInterestType() == InterestType.SIMPLE) {
      throw new IllegalArgumentException("unsupported interest type");
    }
    setName(name);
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

  @Override
  public void setInterestPolicy(InterestPolicy interestPolicy) {
    if (interestPolicy.getInterestType() == InterestType.SIMPLE) {
      throw new IllegalArgumentException("unsupported interest type");
    }

    super.setInterestPolicy(interestPolicy);
  }
}