package com.ua.springstatemachine.infrastructure.statemachine.guards;

import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Transfer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.guard.Guard;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ValidationGuard implements Guard<TransferState, TransferEvent> {

    @Override
    public boolean evaluate(StateContext<TransferState, TransferEvent> context) {
        log.info("🛡️ ValidationGuard: Checking transfer validation rules...");
        
        Transfer transfer = context.getExtendedState().get("transfer", Transfer.class);
        
        if (transfer == null) {
            log.warn("ValidationGuard: Transfer not found in context");
            return false;
        }

        // Check 1: Sum must be greater than 0
        if (transfer.getAmount().amount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            log.warn("ValidationGuard: Amount must be positive. Amount: {}", transfer.getAmount());
            return false;
        }

        // Check 2: Description must not be empty
        if (transfer.getDescription() == null || transfer.getDescription().trim().isEmpty()) {
            log.warn("ValidationGuard: Description cannot be empty");
            return false;
        }

        // Check 3: Accounts must not be the same
        if (transfer.getFromAccount().equals(transfer.getToAccount())) {
            log.warn("ValidationGuard: Cannot transfer to the same account");
            return false;
        }

        log.info("✅ ValidationGuard: All validation rules passed");
        return true;
    }
}