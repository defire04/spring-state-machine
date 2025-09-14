package com.ua.springstatemachine.infrastructure.web.mapper.account;

import com.ua.springstatemachine.domain.model.Account;
import com.ua.springstatemachine.infrastructure.web.dto.account.AccountResponse;
import com.ua.springstatemachine.infrastructure.web.dto.account.CreateAccountRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface AccountDtoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accountNumber", ignore = true) 
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "balance", source = "initialBalance")
    Account toDomain(CreateAccountRequest request);

    @Mapping(target = "balance", source = "balance")
    @Mapping(target = "currency", source = "currency")
    @Mapping(target = "accountNumber", source = "accountNumber")
    AccountResponse toResponse(Account domain);
}