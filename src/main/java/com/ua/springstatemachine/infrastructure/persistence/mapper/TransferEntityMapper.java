package com.ua.springstatemachine.infrastructure.persistence.mapper;

import com.ua.springstatemachine.domain.model.Transfer;
import com.ua.springstatemachine.infrastructure.persistence.entity.TransferEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper between Domain Transfer model and Entity TransferEntity
 * This is an anti-corruption layer between Domain and Infrastructure
 */
@Mapper(componentModel = "spring")
public interface TransferEntityMapper {

    @Mapping(target = "fromAccountValue", source = "fromAccount.value")
    @Mapping(target = "fromAccountType", source = "fromAccount.type")
    @Mapping(target = "toAccountValue", source = "toAccount.value")
    @Mapping(target = "toAccountType", source = "toAccount.type")
    @Mapping(target = "amount", source = "amount.amount")
    @Mapping(target = "currency", source = "amount.currency")
    TransferEntity toEntity(Transfer domain);

    @Mapping(target = "fromAccount", expression = "java(new AccountNumber(entity.getFromAccountValue(), entity.getFromAccountType()))")
    @Mapping(target = "toAccount", expression = "java(new AccountNumber(entity.getToAccountValue(), entity.getToAccountType()))")
    @Mapping(target = "amount", expression = "java(new Money(entity.getAmount(), entity.getCurrency()))")
    Transfer toDomain(TransferEntity entity);
}