package com.ua.springstatemachine.domain.enums;

import lombok.Getter;

@Getter
public enum AccountType {
    CARD("Bank card number"),
    IBAN("International Bank Account Number"),
    UNKNOWN("Unknown account type");

    private final String description;

    AccountType(String description) {
        this.description = description;
    }

}