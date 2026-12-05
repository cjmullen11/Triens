package com.cmullen.triens.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class BankAccount extends FinancialAccount {

  @Column(precision = 19, scale = 2)
  private BigDecimal overdraftLimit;
}