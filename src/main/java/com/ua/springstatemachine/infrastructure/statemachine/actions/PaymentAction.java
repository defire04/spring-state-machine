package com.ua.springstatemachine.infrastructure.statemachine.actions;

import com.ua.springstatemachine.application.service.account.AccountService;
import com.ua.springstatemachine.application.service.statemachine.TransferStateMachineService;
import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Account;
import com.ua.springstatemachine.domain.model.Transfer;
import com.ua.springstatemachine.infrastructure.persistence.entity.AccountEntity;
import com.ua.springstatemachine.infrastructure.persistence.mapper.AccountEntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentAction implements Action<TransferState, TransferEvent> {

    private final AccountService accountService;
    private final AccountEntityMapper entityMapper;

    @Override
    public void execute(StateContext<TransferState, TransferEvent> context) {
        log.info("PaymentAction: Processing payment...");

        Transfer transfer = context.getExtendedState().get("transfer", Transfer.class);

        if (transfer == null) {
            log.error("PaymentAction: Transfer not found in context");
            throw new RuntimeException("Missing transfer in context");
        }

        try {
            String fromAccountNumber = transfer.getFromAccount().value();
            String toAccountNumber = transfer.getToAccount().value();

            AccountEntity fromAccountEntity = accountService.findByAccountNumber(fromAccountNumber);
            AccountEntity toAccountEntity = accountService.findByAccountNumber(toAccountNumber);

            Account fromAccount = entityMapper.toDomain(fromAccountEntity);
            Account toAccount = entityMapper.toDomain(toAccountEntity);

            log.info("PaymentAction: Debiting {} from account {}",
                    transfer.getAmount(), fromAccountNumber);

            fromAccount.updateBalance(transfer.getAmount().amount().negate());
            AccountEntity updatedFromEntity = entityMapper.toEntity(fromAccount);
            accountService.update(updatedFromEntity);

            log.info("PaymentAction: Crediting {} to account {}",
                    transfer.getAmount(), toAccountNumber);

            toAccount.updateBalance(transfer.getAmount().amount());
            AccountEntity updatedToEntity = entityMapper.toEntity(toAccount);
            accountService.update(updatedToEntity);

            log.info("PaymentAction: Payment processed successfully for transfer {}",
                    transfer.getId());

        } catch (Exception e) {
            log.error("PaymentAction: Payment processing failed for transfer {}",
                    transfer.getId(), e);

            Message<TransferEvent> message = MessageBuilder.withPayload(TransferEvent.FAIL).build();
            StateMachineEventResult<TransferState, TransferEvent> result = context.getStateMachine().sendEvent(Mono.just(message)).blockLast();

            throw new RuntimeException("Payment processing failed", e);
        }
    }
}