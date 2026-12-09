package com.vishu.project.corebank.controller;

import com.vishu.project.corebank.dto.CreateAccountRequest;
import com.vishu.project.corebank.dto.AmountRequest;
import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.exception.CustomerNotFoundException;
import com.vishu.project.corebank.exception.InsufficientFundsException;
import com.vishu.project.corebank.exception.MinimumBalanceViolationException;
import com.vishu.project.corebank.model.Account;
import com.vishu.project.corebank.service.BankService;
import com.vishu.project.corebank.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/accounts")
@RestController
public class AccountController {

    private final BankService bankService;
    private final AccountService accountService;

    AccountController(BankService bankService, AccountService accountService){
        this.bankService=bankService;
        this.accountService=accountService;
    }

    @GetMapping
    public List<Account> getAll(){
        return accountService.getAllAccounts();
    }

    @PostMapping
    public ResponseEntity<Account> create(@RequestBody CreateAccountRequest request)
            throws CustomerNotFoundException {
        return ResponseEntity.ok(accountService.createAccount(
                request.getAccountNumber(), request.getCustomerId(),
                request.getType(), request.getInitialBalance()));
    }

    @GetMapping("/{accountNumber}")
    public Account getOne(@PathVariable String accountNumber) throws AccountNotFoundException {
        return accountService.getAccount(accountNumber);
    }

    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<String> deposit(@PathVariable String accountNumber,
                                          @RequestBody AmountRequest request)
            throws AccountNotFoundException {
        bankService.deposit(accountNumber, request.getAmount());
        return ResponseEntity.ok("Deposit successful");
    }

    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<String> withdraw(@PathVariable String accountNumber,
                                           @RequestBody AmountRequest request)
            throws AccountNotFoundException, InsufficientFundsException, MinimumBalanceViolationException {
        bankService.withdraw(accountNumber, request.getAmount());
        return ResponseEntity.ok("Withdraw successful");
    }
}
