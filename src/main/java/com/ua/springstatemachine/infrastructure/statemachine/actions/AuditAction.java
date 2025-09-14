package com.ua.springstatemachine.infrastructure.statemachine.actions;

import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Transfer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class AuditAction implements Action<TransferState, TransferEvent> {

    @Override
    public void execute(StateContext<TransferState, TransferEvent> context) {
        Transfer transfer = context.getExtendedState().get("transfer", Transfer.class);
        TransferState sourceState = context.getSource() != null ? context.getSource().getId() : null;
        TransferState targetState = context.getTarget() != null ? context.getTarget().getId() : null;
        TransferEvent event = context.getEvent();
        
        String transferId = transfer != null ? transfer.getId().toString() : "UNKNOWN";
        
        log.info("AUDIT: Transfer={} | Event={} | Transition={}→{} | Timestamp={} | Amount={} | FromAccount={} | ToAccount={}",
            transferId,
            event,
            sourceState,
            targetState,
            LocalDateTime.now(),
            transfer != null ? transfer.getAmount() : "UNKNOWN",
            transfer != null ? transfer.getFromAccount().value() : "UNKNOWN",
            transfer != null ? transfer.getToAccount().value() : "UNKNOWN"
        );

        if (targetState == TransferState.COMPLETED) {
            log.info("AUDIT: Transfer {} successfully completed", transferId);
        } else if (targetState == TransferState.FAILED) {
            log.warn("AUDIT: Transfer {} failed", transferId);
        } else if (targetState == TransferState.CANCELLED) {
            log.info("AUDIT: Transfer {} cancelled", transferId);
        }
    }
}