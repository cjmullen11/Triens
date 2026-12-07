package com.cmullen.triens.dto;

import com.cmullen.triens.model.Recurrence;
import java.time.LocalDate;

public record CreateInvestmentAccountRequest(
    String name,
    String description,
    CreateInterestPolicyRequest createInterestPolicyRequest,
    Recurrence interestRecurrence,
    LocalDate interestFirstRun) {}
