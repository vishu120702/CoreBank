package com.vishu.project.corebank.controller;

import com.vishu.project.corebank.dto.AccountResponse;
import com.vishu.project.corebank.dto.AmountRequest;
import com.vishu.project.corebank.dto.CreateAccountRequest;
import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.exception.CustomerNotFoundException;
import com.vishu.project.corebank.exception.InsufficientFundsException;
import com.vishu.project.corebank.exception.MinimumBalanceViolationException;
import com.vishu.project.corebank.service.AccountService;
import com.vishu.project.corebank.service.BankService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final BankService bankService;
    private final AccountService accountService;

    public AccountController(BankService bankService, AccountService accountService) {
        this.bankService = bankService;
        this.accountService = accountService;
    }

    @GetMapping
    public List<AccountResponse> getAll() {
        return accountService.getAllAccounts().stream()
                .map(AccountResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request)
            throws CustomerNotFoundException {
        AccountResponse created = AccountResponse.from(accountService.createAccount(
                request.getCustomerId(), request.getType(), request.getInitialBalance()));
        return ResponseEntity.created(URI.create("/api/accounts/" + created.accountNumber())).body(created);
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse getOne(@PathVariable String accountNumber) throws AccountNotFoundException {
        return AccountResponse.from(accountService.getAccount(accountNumber));
    }

    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<String> deposit(@PathVariable String accountNumber,
                                          @Valid @RequestBody AmountRequest request)
            throws AccountNotFoundException {
        bankService.deposit(accountNumber, request.getAmount());
        return ResponseEntity.ok("Deposit successful");
    }

    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<String> withdraw(@PathVariable String accountNumber,
                                           @Valid @RequestBody AmountRequest request)
            throws AccountNotFoundException, InsufficientFundsException, MinimumBalanceViolationException {
        bankService.withdraw(accountNumber, request.getAmount());
        return ResponseEntity.ok("Withdraw successful");
    }
}
