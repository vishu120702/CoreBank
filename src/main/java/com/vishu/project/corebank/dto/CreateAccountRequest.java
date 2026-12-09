package com.vishu.project.corebank.dto;

import com.vishu.project.corebank.model.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreateAccountRequest {

    @NotBlank(message = "accountNumber is required")
    private String accountNumber;

    @NotBlank(message = "customerId is required")
    private String customerId;

    @NotNull(message = "type is required")
    private AccountType type;

    @NotNull(message = "initialBalance is required")
    @DecimalMin(value = "0.00", message = "initialBalance cannot be negative")
    @Digits(integer = 17, fraction = 2, message = "at most 2 decimal places")
    private BigDecimal initialBalance;

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }
}
