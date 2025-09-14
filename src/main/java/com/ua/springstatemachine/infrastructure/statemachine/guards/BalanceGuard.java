package com.ua.springstatemachine.infrastructure.statemachine.guards;

import com.ua.springstatemachine.application.service.account.AccountService;
import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Account;
import com.ua.springstatemachine.domain.model.Transfer;
import com.ua.springstatemachine.infrastructure.persistence.entity.AccountEntity;
import com.ua.springstatemachine.infrastructure.persistence.mapper.AccountEntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.guard.Guard;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceGuard implements Guard<TransferState, TransferEvent> {

    private final AccountService accountService;
    private final AccountEntityMapper entityMapper;

    @Override
    public boolean evaluate(StateContext<TransferState, TransferEvent> context) {
        log.info("BalanceGuard: Checking balance sufficiency...");
        
        Transfer transfer = context.getExtendedState().get("transfer", Transfer.class);
        
        if (transfer == null) {
            log.warn("BalanceGuard: Transfer not found in context");
            return false;
        }

        try {
            String fromAccountNumber = transfer.getFromAccount().value();
            
            AccountEntity fromAccountEntity = accountService.findByAccountNumber(fromAccountNumber);
            Account fromAccount = entityMapper.toDomain(fromAccountEntity);

            if (fromAccount.getBalance().compareTo(transfer.getAmount().amount()) < 0) {
                log.warn("BalanceGuard: Insufficient balance. Available: {}, Required: {}",
                    fromAccount.getBalance(), transfer.getAmount().amount());
                return false;
            }

            log.info("BalanceGuard: Balance check passed. Available: {}, Required: {}",
                fromAccount.getBalance(), transfer.getAmount().amount());
            return true;

        } catch (Exception e) {
            log.error("BalanceGuard: Error checking balance", e);
            return false;
        }
    }
}