package com.vishu.project.corebank.dto;

import java.math.BigDecimal;
import java.util.Map;

public class SimulationResult {

    private final int attempts;
    private final Map<String, Long> outcomes;
    private final BigDecimal startingBalance;
    private final BigDecimal finalBalance;
    private final BigDecimal expectedFinalBalance;
    private final boolean consistent;

    public SimulationResult(int attempts, Map<String, Long> outcomes, BigDecimal startingBalance,
                            BigDecimal finalBalance, BigDecimal expectedFinalBalance, boolean consistent) {
        this.attempts = attempts;
        this.outcomes = outcomes;
        this.startingBalance = startingBalance;
        this.finalBalance = finalBalance;
        this.expectedFinalBalance = expectedFinalBalance;
        this.consistent = consistent;
    }

    public int getAttempts() { return attempts; }
    public Map<String, Long> getOutcomes() { return outcomes; }
    public BigDecimal getStartingBalance() { return startingBalance; }
    public BigDecimal getFinalBalance() { return finalBalance; }
    public BigDecimal getExpectedFinalBalance() { return expectedFinalBalance; }
    public boolean isConsistent() { return consistent; }
}