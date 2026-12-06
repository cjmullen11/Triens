package com.cmullen.triens.model;

import java.math.BigDecimal;

public record Holding(Security security, BigDecimal amount) {}
