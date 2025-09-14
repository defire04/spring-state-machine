package com.ua.springstatemachine.infrastructure.web.rest.account;

import com.ua.springstatemachine.application.facade.account.AccountFacade;
import com.ua.springstatemachine.domain.model.Account;
import com.ua.springstatemachine.infrastructure.web.dto.account.AccountResponse;
import com.ua.springstatemachine.infrastructure.web.dto.account.CreateAccountRequest;
import com.ua.springstatemachine.infrastructure.web.dto.account.UpdateBalanceRequest;
import com.ua.springstatemachine.infrastructure.web.mapper.account.AccountDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountFacade accountFacade;
    private final AccountDtoMapper dtoMapper;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody CreateAccountRequest request) {
        Account account = dtoMapper.toDomain(request);
        Account savedAccount = accountFacade.createAccount(account);
        AccountResponse response = dtoMapper.toResponse(savedAccount);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID id) {
        Account account = accountFacade.getAccount(id);
        AccountResponse response = dtoMapper.toResponse(account);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> updateBalance(
            @PathVariable UUID id,
            @RequestBody UpdateBalanceRequest request) {
        Account account = accountFacade.updateBalance(id, request.amount(), request.currency());
        AccountResponse response = dtoMapper.toResponse(account);
        return ResponseEntity.ok(response);
    }

    @GetMapping("")
    public ResponseEntity<List<AccountResponse>> getAll() {
        List<Account> accounts = accountFacade.getAll();
        List<AccountResponse> responses = accounts.stream()
            .map(dtoMapper::toResponse)
            .toList();
        return ResponseEntity.ok(responses);
    }

}