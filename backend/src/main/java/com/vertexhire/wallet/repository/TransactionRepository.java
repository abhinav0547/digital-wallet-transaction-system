package com.vertexhire.wallet.repository;

import com.vertexhire.wallet.model.WalletTransaction;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Repository
public class TransactionRepository {

    private final Map<String, List<WalletTransaction>> byWalletId = new ConcurrentHashMap<>();

    public WalletTransaction save(WalletTransaction transaction) {
        byWalletId.computeIfAbsent(transaction.getWalletId(), k -> new CopyOnWriteArrayList<>()).add(transaction);
        return transaction;
    }

    public List<WalletTransaction> findByWalletId(String walletId) {
        return byWalletId.getOrDefault(walletId, List.of()).stream()
                .sorted(Comparator.comparing(WalletTransaction::getTimestamp).reversed())
                .collect(Collectors.toList());
    }
}
