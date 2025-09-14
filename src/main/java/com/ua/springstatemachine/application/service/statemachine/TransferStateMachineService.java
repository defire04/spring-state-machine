package com.ua.springstatemachine.application.service.statemachine;

import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Transfer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferStateMachineService {

    private final StateMachine<TransferState, TransferEvent> stateMachine;

    public void startMachine() {
        stateMachine.startReactively().block();
        log.info("State Machine started. Current state: {}", getCurrentState());
    }

    public void initializeTransfer(Transfer transfer) {
        log.info("Initializing State Machine context for transfer: {}", transfer.getId());

        stateMachine.getExtendedState().getVariables().put("transfer", transfer);

        log.info("Transfer context initialized: transferId={}, from={}, to={}",
            transfer.getId(), transfer.getFromAccount().value(), transfer.getToAccount().value());
    }

    public void startMachineWithTransfer(Transfer transfer) {
        startMachine();
        initializeTransfer(transfer);
    }

    public boolean sendEvent(TransferEvent event) {
        log.info("Sending event: {} from state: {}", event, getCurrentState());

        Message<TransferEvent> message = MessageBuilder.withPayload(event).build();
        StateMachineEventResult<TransferState, TransferEvent> result = stateMachine.sendEvent(Mono.just(message)).blockLast();

        boolean success = result != null;
        log.info("Event {} processed: {}. New state: {}", event, success, getCurrentState());
        return success;
    }

    public TransferState getCurrentState() {
        return stateMachine.getState() != null ? stateMachine.getState().getId() : null;
    }

    public void stopMachine() {
        stateMachine.stopReactively().block();
        log.info("State Machine stopped");
    }

    public boolean validate() {
        return sendEvent(TransferEvent.VALIDATE);
    }

    public boolean fraudCheck() {
        return sendEvent(TransferEvent.FRAUD_CHECK);
    }

    public boolean process() {
        return sendEvent(TransferEvent.PROCESS);
    }

    public boolean complete() {
        return sendEvent(TransferEvent.COMPLETE);
    }

    public boolean fail() {
        return sendEvent(TransferEvent.FAIL);
    }

    public boolean cancel() {
        return sendEvent(TransferEvent.CANCEL);
    }
}