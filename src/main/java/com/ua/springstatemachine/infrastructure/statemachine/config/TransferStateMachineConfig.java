package com.ua.springstatemachine.infrastructure.statemachine.config;

import com.ua.springstatemachine.domain.enums.TransferEvent;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.infrastructure.statemachine.guards.ValidationGuard;
import com.ua.springstatemachine.infrastructure.statemachine.guards.BalanceGuard;
import com.ua.springstatemachine.infrastructure.statemachine.guards.FraudGuard;
import com.ua.springstatemachine.infrastructure.statemachine.actions.AuditAction;
import com.ua.springstatemachine.infrastructure.statemachine.actions.PaymentAction;
import com.ua.springstatemachine.infrastructure.statemachine.actions.StateUpdateAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

@Slf4j
@Configuration
@EnableStateMachine
@RequiredArgsConstructor
public class TransferStateMachineConfig extends EnumStateMachineConfigurerAdapter<TransferState, TransferEvent> {

    private final ValidationGuard validationGuard;
    private final BalanceGuard balanceGuard;
    private final FraudGuard fraudGuard;
    
    private final AuditAction auditAction;
    private final PaymentAction paymentAction;
    private final StateUpdateAction stateUpdateAction;

    @Override
    public void configure(StateMachineStateConfigurer<TransferState, TransferEvent> states) throws Exception {
        states
            .withStates()
                .initial(TransferState.CREATED)
                .states(java.util.EnumSet.allOf(TransferState.class));
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<TransferState, TransferEvent> transitions) throws Exception {
        transitions
            //  CREATED → VALIDATION
            .withExternal()
                .source(TransferState.CREATED)
                .target(TransferState.VALIDATION)
                .event(TransferEvent.VALIDATE)
                .guard(validationGuard)
                .action(auditAction)
                .action(stateUpdateAction)

            .and()
            
            // VALIDATION → FRAUD_CHECK
            .withExternal()
                .source(TransferState.VALIDATION)
                .target(TransferState.FRAUD_CHECK)
                .event(TransferEvent.FRAUD_CHECK)
                .guard(balanceGuard)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            // FRAUD_CHECK → PROCESSING
            .withExternal()
                .source(TransferState.FRAUD_CHECK)
                .target(TransferState.PROCESSING)
                .event(TransferEvent.PROCESS)
                .guard(fraudGuard)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            // PROCESSING → COMPLETED
            .withExternal()
                .source(TransferState.PROCESSING)
                .target(TransferState.COMPLETED)
                .event(TransferEvent.COMPLETE)
                .action(paymentAction)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            // Failure transitions
            .withExternal()
                .source(TransferState.VALIDATION)
                .target(TransferState.FAILED)
                .event(TransferEvent.FAIL)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            .withExternal()
                .source(TransferState.FRAUD_CHECK)
                .target(TransferState.FAILED)
                .event(TransferEvent.FAIL)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            .withExternal()
                .source(TransferState.PROCESSING)
                .target(TransferState.FAILED)
                .event(TransferEvent.FAIL)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            // Cancellation transitions
            .withExternal()
                .source(TransferState.CREATED)
                .target(TransferState.CANCELLED)
                .event(TransferEvent.CANCEL)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            .withExternal()
                .source(TransferState.VALIDATION)
                .target(TransferState.CANCELLED)
                .event(TransferEvent.CANCEL)
                .action(auditAction)
                .action(stateUpdateAction)
            .and()
            
            .withExternal()
                .source(TransferState.FRAUD_CHECK)
                .target(TransferState.CANCELLED)
                .event(TransferEvent.CANCEL)
                .action(auditAction)
                .action(stateUpdateAction);
    }
}