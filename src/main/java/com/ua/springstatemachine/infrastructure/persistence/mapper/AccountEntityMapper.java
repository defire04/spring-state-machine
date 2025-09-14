package com.ua.springstatemachine.infrastructure.persistence.mapper;

import com.ua.springstatemachine.domain.model.Account;
import com.ua.springstatemachine.infrastructure.persistence.entity.AccountEntity;
import org.mapstruct.Mapper;

/**
 * Mapper between Domain model Account and Entity AccountEntity
 * This is an anti-corruption layer between Domain and Infrastructure
 */
@Mapper(componentModel = "spring")
public interface AccountEntityMapper {

    AccountEntity toEntity(Account domain);
    
    Account toDomain(AccountEntity entity);
}