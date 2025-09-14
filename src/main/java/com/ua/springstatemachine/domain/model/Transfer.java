package com.ua.springstatemachine.domain.model;

import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.enums.TransferType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Getter
public class Transfer {

    private final UUID id;
    private final AccountNumber fromAccount;
    private final AccountNumber toAccount;
    private final Money amount;
    private final String description;
    private final TransferType type;
    private final LocalDateTime createdAt;


    @Setter
    private TransferState state;

    public Transfer(AccountNumber fromAccount, AccountNumber toAccount, Money amount, String description, TransferType type) {
        this.id = UUID.randomUUID();
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.createdAt = LocalDateTime.now();
        this.state = TransferState.CREATED;
    }

    @Builder
    public Transfer(UUID id, AccountNumber fromAccount, AccountNumber toAccount, Money amount, 
                   String description, TransferType type, TransferState state, LocalDateTime createdAt) {
        this.id = id != null ? id : UUID.randomUUID();
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.state = state != null ? state : TransferState.CREATED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transfer transfer = (Transfer) o;
        return Objects.equals(id, transfer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Transfer{id=%s, from=%s, to=%s, amount=%s, state=%s}",
                id, fromAccount, toAccount, amount, state);
    }
}