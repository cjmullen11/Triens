package com.cmullen.triens.dto;

import com.cmullen.triens.model.BankAccount;
import java.math.BigDecimal;

public record CreateRevolvingCreditAccount(
    String name,
    String description,
    CreateInterestPolicyRequest createInterestPolicyRequest,
    BigDecimal creditLimit,
    BankAccount defaultPaymentAccount,
    int statementClosingDay,
    int statementDueDay) {}
