package com.vishu.project.corebank.concurrency;

import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.exception.InsufficientFundsException;
import com.vishu.project.corebank.exception.MinimumBalanceViolationException;
import com.vishu.project.corebank.service.BankService;

import java.math.BigDecimal;
import java.util.concurrent.Callable;

public class WithdrawalSimulator implements Callable<String> {

    private final BankService bankService;
    private final String accountNumber;
    private final BigDecimal amountToWithdraw;

    public WithdrawalSimulator(BankService bankService, String accountNumber, BigDecimal amountToWithdraw) {
        this.bankService = bankService;
        this.accountNumber = accountNumber;
        this.amountToWithdraw = amountToWithdraw;
    }

    @Override
    public String call() {
        try {
            bankService.withdraw(accountNumber, amountToWithdraw);
            return "SUCCESS";
        } catch (AccountNotFoundException e) {
            return "ACCOUNT_NOT_FOUND";
        } catch (InsufficientFundsException e) {
            return "INSUFFICIENT_FUNDS";
        } catch (MinimumBalanceViolationException e) {
            return "MIN_BALANCE_VIOLATION";
        } catch (Exception e) {
            return "ERROR_" + e.getClass().getSimpleName();
        }
    }
}