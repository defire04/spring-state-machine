package com.ua.springstatemachine.infrastructure.web.dto.transfer;

import com.ua.springstatemachine.domain.enums.AccountType;
import com.ua.springstatemachine.domain.enums.TransferType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record CreateTransferRequest(
    @NotBlank(message = "From account number is required")
    String fromAccountNumber,
    
    @NotNull(message = "From account type is required")
    AccountType fromAccountType,
    
    @NotBlank(message = "To account number is required")
    String toAccountNumber,
    
    @NotNull(message = "To account type is required")
    AccountType toAccountType,
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    BigDecimal amount,
    
    @NotBlank(message = "Currency is required")
    String currency,
    
    @NotBlank(message = "Description is required")
    String description,
    
    @NotNull(message = "Transfer type is required")
    TransferType type
) {
}