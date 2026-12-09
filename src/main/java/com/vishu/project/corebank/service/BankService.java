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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional(rollbackFor = Exception.class)
public class BankService {

    private final AccountRepository accountRepository;

    private final TransactionRepository transactionRepository;

    BankService(AccountRepository accountRepository, TransactionRepository transactionRepository){
        this.accountRepository=accountRepository;
        this.transactionRepository=transactionRepository;
    }

    public void deposit(String accountNumber, BigDecimal amount) throws AccountNotFoundException {
        requirePositive(amount);
        Account account = lockAccount(accountNumber);
        credit(account, Money.of(amount));
    }

    public void withdraw(String accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InsufficientFundsException, MinimumBalanceViolationException {
        requirePositive(amount);
        Account account = lockAccount(accountNumber);
        debit(account, Money.of(amount));
    }

    public void transfer(String fromAccount, String toAccount, BigDecimal amount)
            throws AccountNotFoundException, InsufficientFundsException, MinimumBalanceViolationException {

        requirePositive(amount);
        if (fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        BigDecimal value = Money.of(amount);

        // Always lock in the same order (alphabetical), so A->B and B->A can never wait on each other forever
        String firstId = fromAccount.compareTo(toAccount) < 0 ? fromAccount : toAccount;
        String secondId = firstId.equals(fromAccount) ? toAccount : fromAccount;
        Account first = lockAccount(firstId);
        Account second = lockAccount(secondId);

        Account source = first.getAccountNumber().equals(fromAccount) ? first : second;
        Account target = (source == first) ? second : first;

        // If anything below throws, the whole transaction rolls back: no partial transfer, no refund code needed
        debit(source, value);
        credit(target, value);
    }

    // ---- helpers: no @Transactional of their own, they always run inside the caller's transaction ----

    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
    }

    private Account lockAccount(String accountNumber) throws AccountNotFoundException {
        return accountRepository.findByIdForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    private void credit(Account account, BigDecimal amount) {
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        recordTransaction(account.getAccountNumber(), TransactionType.DEPOSIT, amount);
    }

    private void debit(Account account, BigDecimal amount)
            throws InsufficientFundsException, MinimumBalanceViolationException {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(account.getAccountNumber(), account.getBalance(), amount);
        }
        if (account.getBalance().subtract(amount).compareTo(account.getMinimumBalance()) < 0) {
            throw new MinimumBalanceViolationException(account.getAccountNumber(), account.getMinimumBalance());
        }
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        recordTransaction(account.getAccountNumber(), TransactionType.WITHDRAW, amount);
    }

    private void recordTransaction(String accountNumber, TransactionType type, BigDecimal amount) {
        Transaction txn = new Transaction(UUID.randomUUID().toString(), accountNumber, type, amount);
        transactionRepository.save(txn);

        // Write the log file only after the DB commit succeeded (a rollback never reaches the file)
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                TransactionLogger.logTransaction(txn);
            }
        });
    }
}