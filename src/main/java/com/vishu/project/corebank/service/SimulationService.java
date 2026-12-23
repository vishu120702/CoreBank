package com.vishu.project.corebank.service;

import com.vishu.project.corebank.concurrency.WithdrawalSimulator;
import com.vishu.project.corebank.dto.SimulationResult;
import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.util.Money;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class SimulationService {

    private final BankService bankService;
    private final AccountService accountService;

    SimulationService(BankService bankService, AccountService accountService){
        this.bankService=bankService;
        this.accountService=accountService;
    }

    public SimulationResult simulateWithdrawals(String accountNumber, BigDecimal amount, int numberOfThreads)
            throws InterruptedException, AccountNotFoundException {

        BigDecimal value = Money.positive(amount);
        BigDecimal startingBalance = accountService.getAccount(accountNumber).getBalance();

        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            tasks.add(new WithdrawalSimulator(bankService, accountNumber, value));
        }

        List<String> outcomes = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads)) {
            for (Future<String> future : executor.invokeAll(tasks, 30, TimeUnit.SECONDS)) {
                try {
                    outcomes.add(future.get());
                } catch (ExecutionException | CancellationException e) {
                    outcomes.add("ERROR");
                }
            }
        }

        long succeeded = outcomes.stream().filter("SUCCESS"::equals).count();
        BigDecimal finalBalance = accountService.getAccount(accountNumber).getBalance();
        BigDecimal expected = startingBalance.subtract(value.multiply(BigDecimal.valueOf(succeeded)));

        Map<String, Long> summary = outcomes.stream()
                .collect(Collectors.groupingBy(o -> o, Collectors.counting()));

        return new SimulationResult(numberOfThreads, summary, startingBalance, finalBalance,
                expected, finalBalance.compareTo(expected) == 0);
    }
}