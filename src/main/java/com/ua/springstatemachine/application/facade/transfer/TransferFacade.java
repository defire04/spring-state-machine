package com.ua.springstatemachine.application.facade.transfer;

import com.ua.springstatemachine.application.service.statemachine.TransferStateMachineService;
import com.ua.springstatemachine.application.service.transfer.TransferService;
import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Transfer;
import com.ua.springstatemachine.infrastructure.persistence.entity.TransferEntity;
import com.ua.springstatemachine.infrastructure.persistence.mapper.TransferEntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferFacade {

    private final TransferService transferService;
    private final TransferStateMachineService stateMachineService;
    private final TransferEntityMapper entityMapper;

    public Transfer createTransfer(Transfer transfer) {
        log.info("TransferFacade: Creating new transfer");

        TransferEntity entity = entityMapper.toEntity(transfer);
        TransferEntity saved = transferService.save(entity);
        Transfer savedTransfer = entityMapper.toDomain(saved);

        stateMachineService.startMachineWithTransfer(savedTransfer);
        
        log.info("TransferFacade: Transfer {} created and state machine initialized", savedTransfer.getId());
        return savedTransfer;
    }

    public Transfer getTransfer(UUID transferId) {
        log.info("TransferFacade: Getting transfer {}", transferId);
        
        TransferEntity entity = transferService.findById(transferId);
        return entityMapper.toDomain(entity);
    }

    public Transfer validateTransfer(UUID transferId) {
        log.info("TransferFacade: Validating transfer {}", transferId);
        boolean success = stateMachineService.validate();
        if (!success) {
            throw new IllegalStateException("Transfer validation failed");
        }
        return getTransfer(transferId);
    }

    public Transfer fraudCheckTransfer(UUID transferId) {
        log.info("TransferFacade: Running fraud check for transfer {}", transferId);
        boolean success = stateMachineService.fraudCheck();
        if (!success) {
            throw new IllegalStateException("Fraud check failed");
        }
        return getTransfer(transferId);
    }

    public Transfer processTransfer(UUID transferId) {
        log.info("TransferFacade: Processing transfer {}", transferId);
        boolean success = stateMachineService.process();
        if (!success) {
            throw new IllegalStateException("Transfer processing failed");
        }
        return getTransfer(transferId);
    }

    public Transfer completeTransfer(UUID transferId) {
        log.info("TransferFacade: Completing transfer {}", transferId);
        boolean success = stateMachineService.complete();
        if (!success) {
            throw new IllegalStateException("Transfer completion failed");
        }
        return getTransfer(transferId);
    }

    public Transfer failTransfer(UUID transferId) {
        log.info("TransferFacade: Marking transfer {} as failed", transferId);
        stateMachineService.fail();
        return getTransfer(transferId);
    }

    public Transfer cancelTransfer(UUID transferId) {
        log.info("TransferFacade: Cancelling transfer {}", transferId);
        boolean success = stateMachineService.cancel();
        if (!success) {
            throw new IllegalStateException("Transfer cancellation failed");
        }
        return getTransfer(transferId);
    }

    public TransferState getTransferState(UUID transferId) {
        log.info("TransferFacade: Getting state for transfer {}", transferId);
        return stateMachineService.getCurrentState();
    }
}