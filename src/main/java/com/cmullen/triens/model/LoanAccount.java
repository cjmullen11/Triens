package com.cmullen.triens.model;

import jakarta.persistence.Entity;

@Entity
public class LoanAccount extends FinancialAccount {

  protected LoanAccount() {
    // JPA
  }

  public LoanAccount(String name, String description, InterestPolicy interestPolicy) {
    setName(name);
    setDescription(description);
    setInterestPolicy(interestPolicy);
    setActive();
  }

  @Override
  public boolean acceptsLedgerEntryType(LedgerEntryType type) {
    return type == LedgerEntryType.PRINCIPAL || type == LedgerEntryType.INTEREST;
  }

  @Override
  public LedgerEntryType getInterestEntryType() {
    return LedgerEntryType.INTEREST;
  }
}
