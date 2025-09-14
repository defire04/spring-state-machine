package com.ua.springstatemachine.infrastructure.web.dto.transfer;

import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.enums.TransferType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record TransferResponse(
    UUID id,
    String fromAccount,
    String toAccount,
    BigDecimal amount,
    String currency,
    String description,
    TransferType type,
    TransferState state,
    LocalDateTime createdAt
) {
}