package com.ua.springstatemachine.infrastructure.web.rest.transfer;

import com.ua.springstatemachine.application.facade.transfer.TransferFacade;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.model.Transfer;
import com.ua.springstatemachine.infrastructure.web.dto.transfer.CreateTransferRequest;
import com.ua.springstatemachine.infrastructure.web.dto.transfer.TransferResponse;
import com.ua.springstatemachine.infrastructure.web.mapper.transfer.TransferDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferFacade transferFacade;
    private final TransferDtoMapper dtoMapper;

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(@Valid @RequestBody CreateTransferRequest request) {
        Transfer transfer = dtoMapper.toDomain(request);
        Transfer savedTransfer = transferFacade.createTransfer(transfer);
        TransferResponse response = dtoMapper.toResponse(savedTransfer);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{transferId}")
    public ResponseEntity<TransferResponse> getTransfer(@PathVariable UUID transferId) {
        Transfer transfer = transferFacade.getTransfer(transferId);
        TransferResponse response = dtoMapper.toResponse(transfer);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{transferId}/validate")
    public ResponseEntity<TransferResponse> validateTransfer(@PathVariable UUID transferId) {
        Transfer transfer = transferFacade.validateTransfer(transferId);
        TransferResponse response = dtoMapper.toResponse(transfer);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{transferId}/fraud-check")
    public ResponseEntity<TransferResponse> fraudCheckTransfer(@PathVariable UUID transferId) {
        Transfer transfer = transferFacade.fraudCheckTransfer(transferId);
        TransferResponse response = dtoMapper.toResponse(transfer);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{transferId}/process")
    public ResponseEntity<TransferResponse> processTransfer(@PathVariable UUID transferId) {
        Transfer transfer = transferFacade.processTransfer(transferId);
        TransferResponse response = dtoMapper.toResponse(transfer);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{transferId}/complete")
    public ResponseEntity<TransferResponse> completeTransfer(@PathVariable UUID transferId) {
        Transfer transfer = transferFacade.completeTransfer(transferId);
        TransferResponse response = dtoMapper.toResponse(transfer);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{transferId}/fail")
    public ResponseEntity<TransferResponse> failTransfer(@PathVariable UUID transferId) {
        Transfer transfer = transferFacade.failTransfer(transferId);
        TransferResponse response = dtoMapper.toResponse(transfer);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{transferId}/cancel")
    public ResponseEntity<TransferResponse> cancelTransfer(@PathVariable UUID transferId) {
        Transfer transfer = transferFacade.cancelTransfer(transferId);
        TransferResponse response = dtoMapper.toResponse(transfer);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{transferId}/state")
    public ResponseEntity<TransferState> getTransferState(@PathVariable UUID transferId) {
        TransferState state = transferFacade.getTransferState(transferId);
        return ResponseEntity.ok(state);
    }
}