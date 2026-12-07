package com.cmullen.triens.dto;

import java.math.BigDecimal;

public record CreateBankAccountRequest(
    String name,
    String description,
    BigDecimal overdraftLimit,
    CreateInterestPolicyRequest createInterestPolicyRequest) {}
