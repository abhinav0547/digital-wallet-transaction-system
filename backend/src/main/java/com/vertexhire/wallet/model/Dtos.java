package com.vertexhire.wallet.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class Dtos {

    public record RegisterRequest(
            @Email(message = "must be a valid email") @NotBlank String email,
            @NotBlank @Size(min = 8, message = "password must be at least 8 characters") String password,
            @NotBlank String fullName,
            @NotBlank(message = "currency is required, e.g. USD") String currency
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            String accessToken,
            String tokenType,
            long expiresInSeconds,
            String role
    ) {}

    public record WalletSummaryResponse(
            String walletId,
            BigDecimal balance,
            String currency,
            String maskedAccountNumber
    ) {}

    public record TransactionRequest(
            @NotNull WalletTransaction.TransactionType type,
            @NotNull @DecimalMin(value = "0.01", message = "amount must be positive") BigDecimal amount,
            @NotBlank String description
    ) {}

    public record TransactionView(
            String transactionId,
            WalletTransaction.TransactionType type,
            BigDecimal amount,
            BigDecimal runningBalance,
            String description,
            Instant timestamp
    ) {}

    public record TransactionHistoryResponse(
            List<TransactionView> transactions,
            boolean servedFromCache,
            long queryTimeMs
    ) {}

    public record AdminUserView(
            String userId,
            String email,
            String fullName,
            String role,
            BigDecimal walletBalance
    ) {}
}
