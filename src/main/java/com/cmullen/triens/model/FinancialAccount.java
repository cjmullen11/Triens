package com.cmullen.triens.model;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;

@Entity
public abstract class FinancialAccount extends LedgerAccount {
  @Embedded private InterestPolicy interestPolicy;
}