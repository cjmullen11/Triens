package com.cmullen.triens.model;


import jakarta.persistence.Entity;

@Entity
public class InvestmentAccount extends FinancialAccount {
  @Override
  public boolean acceptsScurities() {
    return true;
  }
}
