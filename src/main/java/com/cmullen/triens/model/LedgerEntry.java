package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;

@Entity
public class LedgerEntry extends TransactionEntry {

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal amount;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private LedgerEntryType type;

  public LedgerEntry(LedgerAccount account, BigDecimal amount, LedgerEntryType type) {
    super(account);

    if (type == null || !account.acceptsLedgerEntryType(type)) {
      throw new IllegalArgumentException(
          "Ledger entry type " + type + " is not permitted for this account");
    }

    this.amount = amount;
    this.type = type;
  }

  public LedgerEntry() {
    // JPA
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public LedgerEntryType getType() {
    return type;
  }
}