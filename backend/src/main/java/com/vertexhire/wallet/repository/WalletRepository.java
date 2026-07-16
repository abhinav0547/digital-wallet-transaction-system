package com.vertexhire.wallet.repository;

import com.vertexhire.wallet.model.Wallet;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class WalletRepository {

    private final Map<String, Wallet> byId = new ConcurrentHashMap<>();
    private final Map<String, String> walletIdByUserId = new ConcurrentHashMap<>();

    public Wallet save(Wallet wallet) {
        byId.put(wallet.getWalletId(), wallet);
        walletIdByUserId.put(wallet.getUserId(), wallet.getWalletId());
        return wallet;
    }

    public Optional<Wallet> findById(String walletId) {
        return Optional.ofNullable(byId.get(walletId));
    }

    public Optional<Wallet> findByUserId(String userId) {
        return Optional.ofNullable(walletIdByUserId.get(userId)).flatMap(this::findById);
    }
}
