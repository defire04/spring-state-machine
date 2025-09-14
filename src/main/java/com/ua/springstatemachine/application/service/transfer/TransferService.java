package com.ua.springstatemachine.application.service.transfer;

import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.infrastructure.persistence.entity.TransferEntity;
import com.ua.springstatemachine.infrastructure.persistence.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository transferRepository;

    @Transactional
    public TransferEntity save(TransferEntity entity) {
        return transferRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public TransferEntity findById(UUID transferId) {
        return transferRepository.findById(transferId)
            .orElseThrow(() -> new IllegalArgumentException("Transfer not found: " + transferId));
    }

    @Transactional
    public TransferEntity update(TransferEntity entity) {
        return transferRepository.save(entity);
    }

    @Transactional
    public void updateTransferState(UUID transferId, TransferState newState) {
        log.info("TransferService: Updating transfer {} state to {}", transferId, newState);
        
        TransferEntity entity = findById(transferId);
        entity.setState(newState);
        this.save(entity);
        
        log.info("TransferService: Transfer {} state updated to {}", transferId, newState);
    }
}