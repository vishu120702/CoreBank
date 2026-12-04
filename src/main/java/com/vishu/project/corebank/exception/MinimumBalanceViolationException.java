package com.vishu.project.corebank.exception;

import java.math.BigDecimal;

public class MinimumBalanceViolationException extends Exception {
    public MinimumBalanceViolationException(String accountNumber, BigDecimal minBalance) {
        super("Withdrawal would breach minimum balance of " + minBalance + " for account " + accountNumber);
    }
}