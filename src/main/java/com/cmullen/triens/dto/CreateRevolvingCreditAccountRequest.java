package com.cmullen.triens.dto;

import com.cmullen.triens.model.BankAccount;
import com.cmullen.triens.model.Recurrence;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRevolvingCreditAccountRequest(
    String name,
    String description,
    CreateInterestPolicyRequest createInterestPolicyRequest,
    BigDecimal creditLimit,
    BankAccount defaultPaymentAccount,
    int statementClosingDay,
    int statementDueDay,
    Recurrence interestRecurrence,
    LocalDate interestFirstRun) {}
