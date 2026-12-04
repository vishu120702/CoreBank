package com.vishu.project.corebank.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String accountNumber, BigDecimal balance, BigDecimal requestedAmount) {
        super("Insufficient funds in account " + accountNumber + ": balance=" + balance
                + ", requested=" + requestedAmount);
    }
}