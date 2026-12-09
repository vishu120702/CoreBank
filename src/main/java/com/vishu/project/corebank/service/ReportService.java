package com.vishu.project.corebank.service;

import com.vishu.project.corebank.model.Account;
import com.vishu.project.corebank.model.Transaction;
import com.vishu.project.corebank.model.TransactionType;
import com.vishu.project.corebank.repository.AccountRepository;
import com.vishu.project.corebank.repository.TransactionRepository;
import com.vishu.project.corebank.util.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final AccountRepository accountRepository;

    private final TransactionRepository transactionRepository;

    ReportService(AccountRepository accountRepository, TransactionRepository transactionRepository){
        this.accountRepository=accountRepository;
        this.transactionRepository=transactionRepository;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public BigDecimal getTotalBankBalance() {
        return accountRepository.findAll().stream()
                .map(Account::getBalance)
                .reduce(Money.ZERO, BigDecimal::add);
    }

    public List<Transaction> getHighValueTransactions(BigDecimal threshold) {
        return transactionRepository.findByAmountGreaterThan(threshold);
    }

    public Map<TransactionType, List<Transaction>> getTransactionsByType() {
        return transactionRepository.findAll().stream()
                .collect(Collectors.groupingBy(Transaction::getType));
    }

    public Optional<Account> getHighestBalanceAccount() {
        return accountRepository.findAll().stream()
                .max(Comparator.comparing(Account::getBalance));
    }
}