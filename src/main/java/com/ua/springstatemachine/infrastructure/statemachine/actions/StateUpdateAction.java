package com.ua.springstatemachine.infrastructure.statemachine.actions;

import com.ua.springstatemachine.application.service.transfer.TransferService;
import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Transfer;
import com.ua.springstatemachine.infrastructure.persistence.entity.TransferEntity;
import com.ua.springstatemachine.infrastructure.persistence.mapper.TransferEntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StateUpdateAction implements Action<TransferState, TransferEvent> {

    private final TransferService transferService;
    private final TransferEntityMapper entityMapper;

    @Override
    public void execute(StateContext<TransferState, TransferEvent> context) {
        log.info("StateUpdateAction: Updating transfer state in database...");
        
        Transfer transfer = context.getExtendedState().get("transfer", Transfer.class);
        TransferState newState = context.getTarget().getId();
        
        if (transfer == null) {
            log.error("StateUpdateAction: Transfer not found in context");
            return;
        }

        try {
            transfer.setState(newState);
            context.getExtendedState().getVariables().put("transfer", transfer);
            
            TransferEntity entity = entityMapper.toEntity(transfer);
            transferService.update(entity);
            
            log.info("StateUpdateAction: Transfer {} state updated to {}",
                transfer.getId(), newState);
            
        } catch (Exception e) {
            log.error("StateUpdateAction: Failed to update transfer state", e);
            throw new RuntimeException("Failed to update transfer state", e);
        }
    }
}