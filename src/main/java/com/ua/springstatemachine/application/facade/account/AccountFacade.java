package com.ua.springstatemachine.application.facade.account;

import com.ua.springstatemachine.application.service.account.AccountService;
import com.ua.springstatemachine.domain.model.Account;
import com.ua.springstatemachine.infrastructure.persistence.entity.AccountEntity;
import com.ua.springstatemachine.infrastructure.persistence.mapper.AccountEntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountFacade {

    private final AccountService accountService;
    private final AccountEntityMapper entityMapper;

    public Account createAccount(Account account) {
        log.info("AccountFacade: Creating new account");

        AccountEntity entity = entityMapper.toEntity(account);
        AccountEntity saved = accountService.save(entity);
        Account savedAccount = entityMapper.toDomain(saved);

        log.info("AccountFacade: Account {} created", savedAccount.getId());
        return savedAccount;
    }

    public Account getAccount(UUID id) {
        log.info("AccountFacade: Getting account {}", id);

        AccountEntity entity = accountService.findById(id);
        return entityMapper.toDomain(entity);
    }

    public Account updateBalance(UUID id, BigDecimal amount, String currency) {
        log.info("AccountFacade: Processing balance update for account {} by amount {}", id, amount);

        AccountEntity entity = accountService.findById(id);
        Account account = entityMapper.toDomain(entity);

        if (!account.getCurrency().equals(currency)) {
            throw new IllegalArgumentException(
                    String.format("Currency mismatch: account has %s, but requested %s",
                            account.getCurrency(), currency));
        }

        BigDecimal oldBalance = account.getBalance();

        account.updateBalance(amount);

        AccountEntity updatedEntity = entityMapper.toEntity(account);
        AccountEntity saved = accountService.update(updatedEntity);

        log.info("AccountFacade: Balance updated from {} to {} for account {}",
                oldBalance, account.getBalance(), id);

        return entityMapper.toDomain(saved);
    }

    public List<Account> getAll() {
        return accountService.getAll().stream()
                .map(entityMapper::toDomain)
                .toList();
    }

}