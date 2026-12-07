package com.cmullen.triens.dto;

import com.cmullen.triens.model.InterestType;
import com.cmullen.triens.model.Recurrence;
import java.math.BigDecimal;

public record CreateInterestPolicyRequest(
    InterestType type, BigDecimal annualRate, Recurrence recurrence, int postingDelayNumDays) {}
