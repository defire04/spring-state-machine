package com.ua.springstatemachine.infrastructure.web.dto.account;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record UpdateBalanceRequest(
    BigDecimal amount,
    String currency,
    String description
) {
}