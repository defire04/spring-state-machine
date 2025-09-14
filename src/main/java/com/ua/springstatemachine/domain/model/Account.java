package com.ua.springstatemachine.domain.model;

import com.ua.springstatemachine.domain.enums.AccountType;
import com.ua.springstatemachine.infrastructure.web.mapper.annotation.Default;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

@Getter
public class Account {

    private final UUID id;
    private final String accountNumber;
    private final AccountType type;
    private final String currency;
    private final LocalDateTime createdAt;

    @Setter
    private BigDecimal balance;

    public Account(AccountType type, BigDecimal initialBalance, String currency) {
        this.id = UUID.randomUUID();
        this.accountNumber = generateAccountNumber(type);
        this.type = type;
        this.currency = currency != null ? currency : "UAH";
        this.balance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
    }


    @Default
    public Account(UUID id, String accountNumber, AccountType type, String currency, BigDecimal balance, LocalDateTime createdAt) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.type = type;
        this.currency = currency;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    private String generateAccountNumber(AccountType type) {
        Random random = new Random();
        switch (type) {
            case CARD:
                String prefix = random.nextBoolean() ? "4149" : "5168";
                StringBuilder cardNumber = new StringBuilder(prefix);
                for (int i = 0; i < 12; i++) {
                    cardNumber.append(random.nextInt(10));
                }
                return cardNumber.toString();

            case IBAN:
                StringBuilder iban = new StringBuilder("UA");
                for (int i = 0; i < 27; i++) {
                    iban.append(random.nextInt(10));
                }
                return iban.toString();

            default:
                throw new IllegalArgumentException("Cannot generate account number for type: " + type);
        }
    }

    public boolean hasEnoughBalance(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    public void debit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }
        if (!hasEnoughBalance(amount)) {
            throw new IllegalArgumentException("Insufficient balance. Available: " + balance + ", Required: " + amount);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        this.balance = this.balance.add(amount);
    }

    public void updateBalance(BigDecimal changeAmount) {
        if (changeAmount.compareTo(BigDecimal.ZERO) > 0) {
            credit(changeAmount);
        } else if (changeAmount.compareTo(BigDecimal.ZERO) < 0) {
            debit(changeAmount.abs());
        }
    }

    public AccountNumber toAccountNumber() {
        return new AccountNumber(this.accountNumber, this.type);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return Objects.equals(id, account.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Account{id=%s, number=%s, type=%s, balance=%s}",
                id, accountNumber, type, balance);
    }
}