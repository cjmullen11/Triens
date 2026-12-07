package com.cmullen.triens.model;

import jakarta.persistence.Entity;

@Entity
public class InvestmentAccount extends FinancialAccount {

  protected InvestmentAccount() {
    // JPA
  }

  public InvestmentAccount(String name, String description, InterestPolicy interestPolicy) {
    setName(name);
    setInterestPolicy(interestPolicy);
    setDescription(description);
  }

  @Override
  public boolean acceptsScurities() {
    return true;
  }
}
