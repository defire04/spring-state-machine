package com.ua.springstatemachine.infrastructure.persistence.entity;

import com.ua.springstatemachine.domain.enums.AccountType;
import com.ua.springstatemachine.domain.enums.TransferState;
import com.ua.springstatemachine.domain.enums.TransferType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.UUID;

@Entity
@Table(name = "transfers")
@Getter
@Setter
@NoArgsConstructor
public class TransferEntity {

    @Id
    private UUID id;

    @Column(name = "from_account_value", nullable = false)
    private String fromAccountValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_account_type", nullable = false)
    private AccountType fromAccountType;

    @Column(name = "to_account_value", nullable = false)
    private String toAccountValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_account_type", nullable = false)
    private AccountType toAccountType;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private Currency currency;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_type", nullable = false)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false)
    private TransferState state;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (state == null) {
            state = TransferState.CREATED;
        }
    }
}