package com.vertexhire.wallet.model;

import java.math.BigDecimal;

public class Wallet {
    private final String walletId;
    private final String userId;
    private final String currency;
    /** AES-encrypted at rest; only ever decrypted transiently for display, and masked even then. */
    private final String encryptedAccountNumber;
    private volatile BigDecimal balance;

    public Wallet(String walletId, String userId, String currency, String encryptedAccountNumber, BigDecimal balance) {
        this.walletId = walletId;
        this.userId = userId;
        this.currency = currency;
        this.encryptedAccountNumber = encryptedAccountNumber;
        this.balance = balance;
    }

    public String getWalletId() { return walletId; }
    public String getUserId() { return userId; }
    public String getCurrency() { return currency; }
    public String getEncryptedAccountNumber() { return encryptedAccountNumber; }

    public BigDecimal getBalance() { return balance; }
    public synchronized void setBalance(BigDecimal balance) { this.balance = balance; }
}
