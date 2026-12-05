package com.cmullen.triens.dto;

import com.cmullen.triens.model.LedgerEntryType;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateLedgerEntryRequest(UUID accountId, BigDecimal amount, LedgerEntryType type)
    implements CreateTransactionEntryRequest {}
