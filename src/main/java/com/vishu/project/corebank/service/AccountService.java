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
import com.vishu.project.corebank.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final IdGenerator idGenerator;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository,
                          IdGenerator idGenerator) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.idGenerator = idGenerator;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        return accountRepository.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    public Account createAccount(String customerId, AccountType type, BigDecimal initialBalance)
            throws CustomerNotFoundException {

        Customer owner = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        String accountNumber = idGenerator.nextAccountNumber(type);
        Account account = (type == AccountType.SAVINGS)
                ? new SavingsAccount(accountNumber, initialBalance, owner)
                : new CurrentAccount(accountNumber, initialBalance, owner);

        return accountRepository.save(account);
    }
}
