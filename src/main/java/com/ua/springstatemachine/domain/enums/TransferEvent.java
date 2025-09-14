package com.ua.springstatemachine.domain.enums;

import lombok.Getter;

@Getter
public enum TransferEvent {
    VALIDATE("Start validation process"),
    FRAUD_CHECK("Start fraud detection check"),
    PROCESS("Start payment processing"),
    COMPLETE("Complete transfer successfully"),
    FAIL("Mark transfer as failed"),
    CANCEL("Cancel the transfer");

    private final String description;

    TransferEvent(String description) {
        this.description = description;
    }

}