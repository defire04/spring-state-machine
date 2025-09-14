package com.ua.springstatemachine.infrastructure.web.dto.account;

import com.ua.springstatemachine.domain.enums.AccountType;

import java.math.BigDecimal;

public record CreateAccountRequest(
        AccountType type,
        BigDecimal initialBalance,
        String currency
) {
}