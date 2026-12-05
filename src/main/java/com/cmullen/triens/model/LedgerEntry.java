package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class LedgerEntry extends TransactionEntry {

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal amount;

  @Column(nullable = false)
  private LedgerEntryType type;

  public LedgerEntry(LedgerAccount account, BigDecimal amount, LedgerEntryType type) {
    super(account);
    this.amount = amount;
    this.type = type;
  }

  public LedgerEntry() {
    // JPA
  }

  public BigDecimal getAmount() {
    return amount;
  }
}