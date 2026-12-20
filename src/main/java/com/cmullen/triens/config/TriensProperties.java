package com.cmullen.triens.config;

import java.time.ZoneId;
import java.util.Currency;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "triens")
public record TriensProperties(
    ZoneId timeZone,
    Currency currency,
    Scheduling scheduling,
    boolean autoApproveInterestTransactions) {

  public record Scheduling(int maxLeadDays, String cron) {}
}