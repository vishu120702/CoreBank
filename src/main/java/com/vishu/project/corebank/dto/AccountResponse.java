package com.vishu.project.corebank.dto;

import com.vishu.project.corebank.model.Account;
import com.vishu.project.corebank.model.AccountType;
import com.vishu.project.corebank.model.Customer;

import java.math.BigDecimal;

public record AccountResponse(String accountNumber, AccountType type, BigDecimal balance,
                              String customerId, String customerName) {

    public static AccountResponse from(Account account) {
        Customer owner = account.getOwner();
        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                owner.getCustomerId(),
                owner.getName());
    }
}
