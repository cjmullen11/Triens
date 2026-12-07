package com.cmullen.triens.dto;


public record CreateInvestmentAccountRequest(
    String name, String description, CreateInterestPolicyRequest createInterestPolicyRequest) {}
