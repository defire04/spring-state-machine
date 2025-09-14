package com.ua.springstatemachine.infrastructure.web.dto.account;

import com.ua.springstatemachine.domain.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String accountNumber,
        AccountType type,
        BigDecimal balance,
        String currency,
        LocalDateTime createdAt
) {}