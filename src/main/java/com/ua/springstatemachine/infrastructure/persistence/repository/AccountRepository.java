package com.ua.springstatemachine.infrastructure.persistence.repository;

import com.ua.springstatemachine.infrastructure.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, UUID> {
    
    Optional<AccountEntity> findByAccountNumber(String accountNumber);
}
