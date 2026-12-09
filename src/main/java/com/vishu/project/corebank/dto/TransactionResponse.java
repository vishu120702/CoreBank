package com.vishu.project.corebank.dto;

import com.vishu.project.corebank.model.Transaction;
import com.vishu.project.corebank.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(String transactionId, String accountNumber, TransactionType type,
                                  BigDecimal amount, LocalDateTime timestamp) {

    public static TransactionResponse from(Transaction txn) {
        return new TransactionResponse(txn.getTransactionId(), txn.getAccountNumber(),
                txn.getType(), txn.getAmount(), txn.getTimestamp());
    }
}
