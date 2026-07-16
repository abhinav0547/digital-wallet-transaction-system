package com.vertexhire.wallet.service;

import com.vertexhire.wallet.model.Dtos.AuthResponse;
import com.vertexhire.wallet.model.Dtos.LoginRequest;
import com.vertexhire.wallet.model.Dtos.RegisterRequest;
import com.vertexhire.wallet.model.User;
import com.vertexhire.wallet.model.Wallet;
import com.vertexhire.wallet.repository.UserRepository;
import com.vertexhire.wallet.repository.WalletRepository;
import com.vertexhire.wallet.security.EncryptionService;
import com.vertexhire.wallet.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.UUID;

/**
 * User onboarding and login - "developing a secure digital wallet platform enabling
 * user onboarding" from the resume. Registration creates both the User record and a
 * Wallet with a randomly generated, AES-encrypted account number in one step, so a
 * new user has a usable wallet immediately.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final EncryptionService encryptionService;
    private final JwtService jwtService;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UserRepository userRepository, WalletRepository walletRepository,
                        PasswordEncoder passwordEncoder, EncryptionService encryptionService, JwtService jwtService) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
        this.encryptionService = encryptionService;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        User user = new User(userId, request.email(), passwordEncoder.encode(request.password()),
                request.fullName(), User.Role.USER);
        userRepository.save(user);

        String walletId = "WAL-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        String accountNumber = generateAccountNumber();
        Wallet wallet = new Wallet(walletId, userId, request.currency(),
                encryptionService.encrypt(accountNumber), BigDecimal.ZERO);
        walletRepository.save(wallet);

        String token = jwtService.issueToken(userId, user.getRole().name());
        return new AuthResponse(token, "Bearer", jwtService.expirationSeconds(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtService.issueToken(user.getUserId(), user.getRole().name());
        return new AuthResponse(token, "Bearer", jwtService.expirationSeconds(), user.getRole().name());
    }

    private String generateAccountNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            sb.append(secureRandom.nextInt(10));
        }
        return sb.toString();
    }
}
