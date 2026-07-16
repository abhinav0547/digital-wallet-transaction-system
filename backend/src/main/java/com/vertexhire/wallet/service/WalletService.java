package com.vertexhire.wallet.service;

import com.vertexhire.wallet.model.Dtos.TransactionHistoryResponse;
import com.vertexhire.wallet.model.Dtos.TransactionRequest;
import com.vertexhire.wallet.model.Dtos.TransactionView;
import com.vertexhire.wallet.model.Dtos.WalletSummaryResponse;
import com.vertexhire.wallet.model.Wallet;
import com.vertexhire.wallet.model.WalletTransaction;
import com.vertexhire.wallet.repository.TransactionRepository;
import com.vertexhire.wallet.repository.WalletRepository;
import com.vertexhire.wallet.security.EncryptionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Balance management and transaction posting - "payment history, transaction
 * tracking, and balance management" from the resume. Every balance change happens
 * through postTransaction(), which keeps the running balance on each transaction
 * record consistent with the wallet's current balance - the same running-ledger
 * pattern real financial systems use so a transaction history can be independently
 * verified against the balance, not just trusted.
 */
@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionQueryService transactionQueryService;
    private final EncryptionService encryptionService;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository,
                          TransactionQueryService transactionQueryService, EncryptionService encryptionService) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.transactionQueryService = transactionQueryService;
        this.encryptionService = encryptionService;
    }

    public WalletSummaryResponse getSummary(String userId) {
        Wallet wallet = requireWallet(userId);
        String decryptedAccountNumber = encryptionService.decrypt(wallet.getEncryptedAccountNumber());
        return new WalletSummaryResponse(wallet.getWalletId(), wallet.getBalance(), wallet.getCurrency(), mask(decryptedAccountNumber));
    }

    public synchronized TransactionView postTransaction(String userId, TransactionRequest request) {
        Wallet wallet = requireWallet(userId);

        BigDecimal newBalance = request.type() == WalletTransaction.TransactionType.CREDIT
                ? wallet.getBalance().add(request.amount())
                : wallet.getBalance().subtract(request.amount());

        if (newBalance.signum() < 0) {
            throw new IllegalArgumentException("Insufficient balance for this debit");
        }

        wallet.setBalance(newBalance);

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        WalletTransaction transaction = new WalletTransaction(
                transactionId, wallet.getWalletId(), request.type(), request.amount(), newBalance, request.description());
        transactionRepository.save(transaction);

        // A new transaction invalidates the cached history for this wallet so the
        // next read is guaranteed fresh, rather than serving a stale cached list.
        transactionQueryService.evictHistoryCache(wallet.getWalletId());

        return toView(transaction);
    }

    public TransactionHistoryResponse getHistory(String userId, boolean forceMeasureFresh) {
        Wallet wallet = requireWallet(userId);

        long start = System.nanoTime();
        List<WalletTransaction> transactions = transactionQueryService.getTransactionHistory(wallet.getWalletId());
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        // A cheap heuristic for the demo: if the call took long enough to have hit
        // the simulated DB latency, it was a cache miss; a fast return means it was
        // served from the Spring cache. Real observability would use actual
        // cache-hit metrics (e.g., Micrometer) rather than timing inference.
        boolean servedFromCache = elapsedMs < 50;

        List<TransactionView> views = transactions.stream().map(this::toView).collect(Collectors.toList());
        return new TransactionHistoryResponse(views, servedFromCache, elapsedMs);
    }

    private Wallet requireWallet(String userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("No wallet found for this user"));
    }

    private TransactionView toView(WalletTransaction t) {
        return new TransactionView(t.getTransactionId(), t.getType(), t.getAmount(), t.getRunningBalance(),
                t.getDescription(), t.getTimestamp());
    }

    private String mask(String accountNumber) {
        if (accountNumber.length() <= 4) return accountNumber;
        return "•".repeat(accountNumber.length() - 4) + accountNumber.substring(accountNumber.length() - 4);
    }
}
