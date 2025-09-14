package com.ua.springstatemachine.domain.enums;

import lombok.Getter;

@Getter
public enum TransferState {
    CREATED("Transfer has been created and awaiting processing"),
    VALIDATION("Transfer data is being validated"),
    FRAUD_CHECK("Transfer is being checked for fraud"),
    PROCESSING("Transfer is being processed by payment system"),
    COMPLETED("Transfer has been successfully completed"),
    FAILED("Transfer has failed during processing"),
    CANCELLED("Transfer has been cancelled");

    private final String description;

    TransferState(String description) {
        this.description = description;
    }

}