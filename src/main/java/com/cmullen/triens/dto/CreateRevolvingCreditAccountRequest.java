package com.cmullen.triens.dto;

import com.cmullen.triens.model.Recurrence;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateRevolvingCreditAccountRequest(
    String name,
    String description,
    CreateInterestPolicyRequest createInterestPolicyRequest,
    BigDecimal creditLimit,
    UUID defaultPaymentAccountUUID,
    int statementToPaymentDelta,
    Recurrence recurrence) {}
