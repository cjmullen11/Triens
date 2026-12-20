package com.cmullen.triens.dto;

import com.cmullen.triens.model.InterestType;
import java.math.BigDecimal;

public record CreateInterestPolicyRequest(
    InterestType type, BigDecimal annualRate, int postingDelayNumDays) {}
