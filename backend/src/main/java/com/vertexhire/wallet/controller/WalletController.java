package com.vertexhire.wallet.controller;

import com.vertexhire.wallet.model.Dtos.TransactionHistoryResponse;
import com.vertexhire.wallet.model.Dtos.TransactionRequest;
import com.vertexhire.wallet.model.Dtos.TransactionView;
import com.vertexhire.wallet.model.Dtos.WalletSummaryResponse;
import com.vertexhire.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public WalletSummaryResponse getSummary(Authentication authentication) {
        return walletService.getSummary(authentication.getName());
    }

    @GetMapping("/transactions")
    public TransactionHistoryResponse getHistory(Authentication authentication) {
        return walletService.getHistory(authentication.getName(), false);
    }

    @PostMapping("/transactions")
    public TransactionView postTransaction(Authentication authentication, @Valid @RequestBody TransactionRequest request) {
        return walletService.postTransaction(authentication.getName(), request);
    }
}
