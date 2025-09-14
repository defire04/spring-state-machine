package com.ua.springstatemachine.infrastructure.statemachine.guards;

import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Transfer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.guard.Guard;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Set;

@Slf4j
@Component
public class FraudGuard implements Guard<TransferState, TransferEvent> {

    private static final BigDecimal HIGH_RISK_AMOUNT = new BigDecimal("500000");
    private static final LocalTime NIGHT_START = LocalTime.of(23, 0);
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);

    // Blacklist of accounts
    private static final Set<String> BLACKLISTED_ACCOUNTS = Set.of(
        "4149499900000000", 
        "5168755500000000",
        "UA000000000000000000000000000"
    );

    @Override
    public boolean evaluate(StateContext<TransferState, TransferEvent> context) {
        log.info("FraudGuard: Checking for fraud indicators...");
        
        Transfer transfer = context.getExtendedState().get("transfer", Transfer.class);
        
        if (transfer == null) {
            log.warn("FraudGuard: Transfer not found in context");
            return false;
        }

        // Check 1: Recipient blacklist
        if (BLACKLISTED_ACCOUNTS.contains(transfer.getToAccount().value())) {
            log.warn("FraudGuard: Recipient account {} is blacklisted",
                transfer.getToAccount().value());
            return false;
        }

        // Check 2: High amount at night
        if (isHighAmountAtNight(transfer)) {
            log.warn("FraudGuard: High amount {} transfer at night time detected",
                transfer.getAmount());
            return false;
        }

        log.info("FraudGuard: No fraud indicators detected");
        return true;
    }

    private boolean isHighAmountAtNight(Transfer transfer) {
        boolean isHighAmount = transfer.getAmount().amount().compareTo(HIGH_RISK_AMOUNT) > 0;
        boolean isNightTime = isNightTime();
        
        log.info("FraudGuard: Amount check - High: {}, Night time: {}", isHighAmount, isNightTime);
        
        return isHighAmount && isNightTime;
    }

    private boolean isNightTime() {
        LocalTime now = LocalTime.now();
        return now.isAfter(NIGHT_START) || now.isBefore(NIGHT_END);
    }
}