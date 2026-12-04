package com.vishu.project.corebank.concurrency;

import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.exception.InsufficientFundsException;
import com.vishu.project.corebank.exception.MinimumBalanceViolationException;
import com.vishu.project.corebank.service.BankService;
import java.math.BigDecimal;

public class WithdrawalSimulator implements Runnable {
    BankService bankService;
    String accountNumber;
    BigDecimal amountToWithdraw;

    public WithdrawalSimulator(BankService bankService, String accountNumber, BigDecimal amountToWithdraw) {
        this.bankService = bankService;
        this.accountNumber = accountNumber;
        this.amountToWithdraw = amountToWithdraw;
    }

    @Override
    public void run() {
        try {
            bankService.withdraw(accountNumber, amountToWithdraw);
            System.out.println(Thread.currentThread().getName() + " withdrew " + amountToWithdraw + " successfully.");
        } catch (AccountNotFoundException | InsufficientFundsException e) {
            System.out.println(Thread.currentThread().getName() + " failed: " + e.getMessage());
        } catch (MinimumBalanceViolationException e) {
            System.out.println(Thread.currentThread().getName() + " failed (min balance): " + e.getMessage());
        }
    }

}
