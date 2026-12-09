package com.vishu.project.corebank.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends Account {

    protected SavingsAccount() {}

    public SavingsAccount(String accountNumber, BigDecimal balance, Customer owner) {
        super(accountNumber, balance, owner);
    }

    @Override
    public BigDecimal getInterestRate(BigDecimal balance) {
        return new BigDecimal("4.0");
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return new BigDecimal("1000.00");
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.SAVINGS;
    }
}