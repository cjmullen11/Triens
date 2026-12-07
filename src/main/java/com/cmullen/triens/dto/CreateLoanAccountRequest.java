package com.cmullen.triens.dto;

public record CreateLoanAccountRequest(
    String name, String description, CreateInterestPolicyRequest createInterestPolicyRequest) {}
