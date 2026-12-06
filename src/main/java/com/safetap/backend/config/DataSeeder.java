package com.safetap.backend.config;

import com.safetap.backend.model.RiskLevel;
import com.safetap.backend.model.Transaction;
import com.safetap.backend.model.TransactionStatus;
import com.safetap.backend.model.User;
import com.safetap.backend.repository.TransactionRepository;
import com.safetap.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Creates two demo users and about 10 normal past transactions each,
 * so the "usual amount" and location baselines exist.
 *
 * Home coordinates are in Nairobi. If you demo from another city,
 * change them here or the geo rule will fire on normal payments.
 *
 * The trusted device is left empty: the first login from a phone binds it.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final double[] PAST_AMOUNTS = {500, 800, 1200, 950, 1500, 700, 1100, 600, 1300, 900};
    private static final String[] RECIPIENTS = {"Mama Mboga", "Kenya Power", "Safaricom", "Uber", "Naivas"};

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public DataSeeder(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public void run(String... args) {
        seed(new User("Amina", "0712345678", 50000, -1.2921, 36.8219));  // Nairobi CBD
        seed(new User("Brian", "0723456789", 50000, -1.2636, 36.8045));  // Westlands
    }

    private void seed(User user) {
        User saved = userRepository.save(user);
        for (int i = 0; i < PAST_AMOUNTS.length; i++) {
            Transaction tx = new Transaction();
            tx.setUserId(saved.getId());
            tx.setAmount(PAST_AMOUNTS[i]);
            tx.setRecipient(RECIPIENTS[i % RECIPIENTS.length]);
            tx.setCreatedAt(Instant.now().minus(i + 1, ChronoUnit.DAYS).minus(i, ChronoUnit.HOURS));
            tx.setLatitude(saved.getHomeLat());
            tx.setLongitude(saved.getHomeLng());
            tx.setDeviceId("seed");
            tx.setRiskScore(0);
            tx.setRiskLevel(RiskLevel.LOW);
            tx.setStatus(TransactionStatus.COMPLETED);
            tx.setReasons("");
            transactionRepository.save(tx);
        }
    }
}
