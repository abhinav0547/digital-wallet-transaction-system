package com.vertexhire.wallet.service;

import com.vertexhire.wallet.model.Dtos.AdminUserView;
import com.vertexhire.wallet.model.User;
import com.vertexhire.wallet.repository.UserRepository;
import com.vertexhire.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Backs the ADMIN-only endpoint - demonstrates role-based access control beyond
 * "logged in or not": a regular USER token is rejected by @PreAuthorize on the
 * controller before this service ever runs, while an ADMIN token can see every
 * user's wallet balance for account-support purposes.
 */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    public AdminService(UserRepository userRepository, WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
    }

    public List<AdminUserView> listAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toView)
                .collect(Collectors.toList());
    }

    private AdminUserView toView(User user) {
        BigDecimal balance = walletRepository.findByUserId(user.getUserId())
                .map(w -> w.getBalance())
                .orElse(BigDecimal.ZERO);
        return new AdminUserView(user.getUserId(), user.getEmail(), user.getFullName(), user.getRole().name(), balance);
    }
}
