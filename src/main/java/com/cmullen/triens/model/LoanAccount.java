package com.cmullen.triens.model;

import jakarta.persistence.Entity;

@Entity
public class LoanAccount extends FinancialAccount {
  @Override
  public boolean acceptsLedgerEntryType(LedgerEntryType type) {
    return type == LedgerEntryType.PRINCIPAL || type == LedgerEntryType.INTEREST;
  }

  @Override
  public LedgerEntryType getInterestEntryType() {
    return LedgerEntryType.INTEREST;
  }
}
