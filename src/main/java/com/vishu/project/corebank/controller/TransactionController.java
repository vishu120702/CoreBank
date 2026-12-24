package com.vishu.project.corebank.controller;

import com.vishu.project.corebank.dto.AccountResponse;
import com.vishu.project.corebank.dto.TransactionResponse;
import com.vishu.project.corebank.dto.TransferRequest;
import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.exception.InsufficientFundsException;
import com.vishu.project.corebank.exception.MinimumBalanceViolationException;
import com.vishu.project.corebank.model.TransactionType;
import com.vishu.project.corebank.service.BankService;
import com.vishu.project.corebank.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final BankService bankService;
    private final ReportService reportService;

    public TransactionController(BankService bankService, ReportService reportService) {
        this.bankService = bankService;
        this.reportService = reportService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest request)
            throws AccountNotFoundException, InsufficientFundsException, MinimumBalanceViolationException {
        bankService.transfer(request.getFromAccount(), request.getToAccount(), request.getAmount());
        return ResponseEntity.ok("Transfer successful");
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> getAll() {
        return reportService.getAllTransactions().stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @GetMapping("/reports/total-balance")
    public BigDecimal totalBalance() {
        return reportService.getTotalBankBalance();
    }

    @GetMapping("/reports/highest-balance")
    public AccountResponse highestBalance() {
        return reportService.getHighestBalanceAccount()
                .map(AccountResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No accounts exist yet"));
    }

    @GetMapping("/reports/high-value")
    public List<TransactionResponse> highValue(@RequestParam BigDecimal threshold) {
        return reportService.getHighValueTransactions(threshold).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @GetMapping("/reports/by-type")
    public Map<TransactionType, List<TransactionResponse>> byType() {
        return reportService.getTransactionsByType().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().map(TransactionResponse::from).toList()));
    }
}
