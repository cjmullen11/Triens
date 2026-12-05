package com.cmullen.triens.config;

import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "triens")
public record TriensProperties(ZoneId timeZone, Scheduling scheduling) {

  public record Scheduling(int maxLeadDays, String cron) {}
}