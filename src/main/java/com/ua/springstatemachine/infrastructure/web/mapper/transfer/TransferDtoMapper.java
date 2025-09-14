package com.ua.springstatemachine.infrastructure.web.mapper.transfer;

import com.ua.springstatemachine.domain.model.AccountNumber;
import com.ua.springstatemachine.domain.model.Money;
import com.ua.springstatemachine.domain.model.Transfer;
import com.ua.springstatemachine.infrastructure.web.dto.transfer.CreateTransferRequest;
import com.ua.springstatemachine.infrastructure.web.dto.transfer.TransferResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Currency;


@Mapper(componentModel = "spring", imports = {Currency.class, AccountNumber.class, Money.class})
public interface TransferDtoMapper {

    @Mapping(target = "fromAccount", expression = "java(new AccountNumber(request.fromAccountNumber(), request.fromAccountType()))")
    @Mapping(target = "toAccount", expression = "java(new AccountNumber(request.toAccountNumber(), request.toAccountType()))")
    @Mapping(target = "amount", expression = "java(new Money(request.amount(), Currency.getInstance(request.currency())))")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "state", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Transfer toDomain(CreateTransferRequest request);

    @Mapping(target = "fromAccount", source = "fromAccount.value")
    @Mapping(target = "toAccount", source = "toAccount.value")
    @Mapping(target = "amount", source = "amount.amount")
    @Mapping(target = "currency", expression = "java(transfer.getAmount().currency().getCurrencyCode())")
    TransferResponse toResponse(Transfer transfer);

    @Named("createAccountNumber")
    default AccountNumber createAccountNumber(String number, com.ua.springstatemachine.domain.enums.AccountType type) {
        return new AccountNumber(number, type);
    }

    @Named("createMoney")
    default Money createMoney(java.math.BigDecimal amount, String currencyCode) {
        return new Money(amount, Currency.getInstance(currencyCode));
    }
}