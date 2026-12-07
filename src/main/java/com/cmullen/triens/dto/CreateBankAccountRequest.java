package com.cmullen.triens.dto;

import com.cmullen.triens.model.Recurrence;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateBankAccountRequest(
    String name,
    String description,
    BigDecimal overdraftLimit,
    CreateInterestPolicyRequest createInterestPolicyRequest,
    Recurrence interestRecurrence,
    LocalDate interestFirstRun) {}
