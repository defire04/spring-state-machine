package com.ua.springstatemachine.domain.enums;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public enum TransferType {
    P2P("Person-to-Person transfer between cards", new BigDecimal("100000")),
    CARD_TRANSFER("Transfer to external bank card", new BigDecimal("50000")),
    INTERBANK("Interbank transfer", new BigDecimal("1000000"));

    private final String description;
    private final BigDecimal dailyLimit;

    TransferType(String description, BigDecimal dailyLimit) {
        this.description = description;
        this.dailyLimit = dailyLimit;
    }

}