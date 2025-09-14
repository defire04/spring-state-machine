package com.ua.springstatemachine.domain.model;

import com.ua.springstatemachine.domain.enums.AccountType;
import org.springframework.lang.NonNull;

import java.util.Objects;

public record AccountNumber(String value, AccountType type) {

    public AccountNumber(String value, AccountType type) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }

        this.value = value.trim();
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AccountNumber that = (AccountNumber) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    @NonNull
    public String toString() {
        return value + " (" + type + ")";
    }
}