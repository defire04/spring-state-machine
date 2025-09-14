package com.ua.springstatemachine.application.service.account;

import com.ua.springstatemachine.infrastructure.persistence.entity.AccountEntity;
import com.ua.springstatemachine.infrastructure.persistence.repository.AccountRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountEntity save(AccountEntity account) {
        return accountRepository.saveAndFlush(account);
    }

    @Transactional(readOnly = true)
    public AccountEntity findById(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    @Transactional
    public AccountEntity update(AccountEntity account) {
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public List<AccountEntity> getAll() {
        return accountRepository.findAll();
    }


    @Transactional(readOnly = true)
    public AccountEntity findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new EntityNotFoundException("Account not found with number: " + accountNumber));
    }
}