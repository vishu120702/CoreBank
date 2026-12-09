package com.vishu.project.corebank.service;

import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.exception.CustomerNotFoundException;
import com.vishu.project.corebank.model.Account;
import com.vishu.project.corebank.model.AccountType;
import com.vishu.project.corebank.model.CurrentAccount;
import com.vishu.project.corebank.model.Customer;
import com.vishu.project.corebank.model.SavingsAccount;
import com.vishu.project.corebank.repository.AccountRepository;
import com.vishu.project.corebank.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.math.BigDecimal;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        return accountRepository.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    public Account createAccount(String accountNumber, String customerId,
                                 AccountType type, BigDecimal initialBalance)
            throws CustomerNotFoundException {

        Customer owner = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        Account account = (type == AccountType.SAVINGS)
                ? new SavingsAccount(accountNumber, initialBalance, owner)
                : new CurrentAccount(accountNumber, initialBalance, owner);

        return accountRepository.save(account);
    }
}
