package com.vertexhire.wallet.model;

import java.math.BigDecimal;
import java.time.Instant;

public class WalletTransaction {
    private final String transactionId;
    private final String walletId;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal runningBalance;
    private final String description;
    private final Instant timestamp;

    public WalletTransaction(String transactionId, String walletId, TransactionType type, BigDecimal amount,
                              BigDecimal runningBalance, String description) {
        this.transactionId = transactionId;
        this.walletId = walletId;
        this.type = type;
        this.amount = amount;
        this.runningBalance = runningBalance;
        this.description = description;
        this.timestamp = Instant.now();
    }

    public String getTransactionId() { return transactionId; }
    public String getWalletId() { return walletId; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getRunningBalance() { return runningBalance; }
    public String getDescription() { return description; }
    public Instant getTimestamp() { return timestamp; }

    public enum TransactionType { CREDIT, DEBIT }
}
