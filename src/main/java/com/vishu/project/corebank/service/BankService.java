package com.vishu.project.corebank.service;

import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.exception.InsufficientFundsException;
import com.vishu.project.corebank.exception.MinimumBalanceViolationException;
import com.vishu.project.corebank.model.Account;
import com.vishu.project.corebank.model.Transaction;
import com.vishu.project.corebank.model.TransactionType;
import com.vishu.project.corebank.repository.AccountRepository;
import com.vishu.project.corebank.repository.TransactionRepository;
import com.vishu.project.corebank.util.Money;
import com.vishu.project.corebank.util.TransactionLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class BankService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public void deposit(String accountNumber, BigDecimal amount) throws AccountNotFoundException {
        BigDecimal value = Money.of(amount);
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        account.setBalance(account.getBalance().add(value));
        accountRepository.save(account);

        Transaction txn = new Transaction(UUID.randomUUID().toString(), accountNumber, TransactionType.DEPOSIT, value);
        transactionRepository.save(txn);
        TransactionLogger.logTransaction(txn);
    }

    public synchronized void withdraw(String accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InsufficientFundsException, MinimumBalanceViolationException {
        BigDecimal value = Money.of(amount);
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        if (account.getBalance().compareTo(value) < 0)
            throw new InsufficientFundsException(accountNumber, account.getBalance(), value);
        else if (account.getBalance().subtract(value).compareTo(account.getMinimumBalance()) < 0)
            throw new MinimumBalanceViolationException(accountNumber, account.getMinimumBalance());
        else {
            account.setBalance(account.getBalance().subtract(value));
            accountRepository.save(account);
            Transaction txn = new Transaction(UUID.randomUUID().toString(), accountNumber, TransactionType.WITHDRAW, value);
            transactionRepository.save(txn);
            TransactionLogger.logTransaction(txn);
        }
    }

    public void transfer(String fromAccount, String toAccount, BigDecimal amount)
            throws AccountNotFoundException, InsufficientFundsException, MinimumBalanceViolationException {
        withdraw(fromAccount, amount);
        try {
            deposit(toAccount, amount);
        } catch (AccountNotFoundException e) {
            deposit(fromAccount, amount);
            throw e;
        }
    }
}