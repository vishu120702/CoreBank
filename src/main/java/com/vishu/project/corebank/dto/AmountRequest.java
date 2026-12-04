// AmountRequest.java — reused for BOTH deposit and withdraw (same shape: just an amount)
package com.vishu.project.corebank.dto;

import java.math.BigDecimal;

public class AmountRequest {
    private BigDecimal amount;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}