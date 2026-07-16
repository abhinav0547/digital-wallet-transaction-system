package com.vertexhire.wallet.config;

import com.vertexhire.wallet.model.User;
import com.vertexhire.wallet.model.Wallet;
import com.vertexhire.wallet.model.WalletTransaction;
import com.vertexhire.wallet.repository.TransactionRepository;
import com.vertexhire.wallet.repository.UserRepository;
import com.vertexhire.wallet.repository.WalletRepository;
import com.vertexhire.wallet.security.EncryptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds a demo USER account, a demo ADMIN account, and a few starter transactions
 * on startup, so the frontend has something to log into and display immediately
 * without requiring manual registration first. Credentials are printed to the
 * console log on startup.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final EncryptionService encryptionService;

    public DemoDataSeeder(UserRepository userRepository, WalletRepository walletRepository,
                           TransactionRepository transactionRepository, PasswordEncoder passwordEncoder,
                           EncryptionService encryptionService) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
        this.encryptionService = encryptionService;
    }

    @Override
    public void run(String... args) {
        seedUser("USR-DEMO0001", "demo@vertexhire.dev", "Demo123!", "Demo User", User.Role.USER,
                "WAL-DEMO0001", "USD", "441278903215", new BigDecimal("1250.00"));

        seedUser("USR-ADMIN001", "admin@vertexhire.dev", "Admin123!", "Platform Admin", User.Role.ADMIN,
                "WAL-ADMIN001", "USD", "552390871122", new BigDecimal("0.00"));

        log.info("Demo accounts ready -> USER: demo@vertexhire.dev / Demo123!  |  ADMIN: admin@vertexhire.dev / Admin123!");
    }

    private void seedUser(String userId, String email, String rawPassword, String fullName, User.Role role,
                           String walletId, String currency, String accountNumber, BigDecimal startingBalance) {
        User user = new User(userId, email, passwordEncoder.encode(rawPassword), fullName, role);
        userRepository.save(user);

        Wallet wallet = new Wallet(walletId, userId, currency, encryptionService.encrypt(accountNumber), BigDecimal.ZERO);
        walletRepository.save(wallet);

        if (startingBalance.signum() > 0) {
            wallet.setBalance(startingBalance);
            WalletTransaction seedTxn = new WalletTransaction(
                    "TXN-SEED0001", walletId, WalletTransaction.TransactionType.CREDIT,
                    startingBalance, startingBalance, "Initial demo balance");
            transactionRepository.save(seedTxn);
        }
    }
}
