package com.vishu.project.corebank.controller;

import com.vishu.project.corebank.dto.SimulateWithdrawalsRequest;
import com.vishu.project.corebank.dto.SimulationResult;
import com.vishu.project.corebank.exception.AccountNotFoundException;
import com.vishu.project.corebank.service.SimulationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulate")
public class ConcurrencyController {

    private final SimulationService simulationService;

    ConcurrencyController(SimulationService simulationService){
        this.simulationService=simulationService;
    }
    @PostMapping("/withdrawals")
    public ResponseEntity<SimulationResult> simulateWithdrawals(@Valid @RequestBody SimulateWithdrawalsRequest request)
            throws InterruptedException, AccountNotFoundException {
        return ResponseEntity.ok(simulationService.simulateWithdrawals(
                request.getAccountNumber(), request.getAmount(), request.getNumberOfThreads()));
    }
}