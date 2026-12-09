package com.vishu.project.corebank.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CURRENT")
public class CurrentAccount extends Account {

    protected CurrentAccount() {}

    public CurrentAccount(String accountNumber, BigDecimal balance, Customer owner) {
        super(accountNumber, balance, owner);
    }

    @Override
    public BigDecimal getInterestRate(BigDecimal balance) {
        return balance.compareTo(new BigDecimal("50000")) > 0 ? new BigDecimal("3.5") : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return new BigDecimal("5000.00");
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.CURRENT;
    }
}