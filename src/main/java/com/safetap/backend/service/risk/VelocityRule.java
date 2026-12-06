package com.safetap.backend.service.risk;

import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.model.Transaction;
import com.safetap.backend.model.TransactionStatus;
import com.safetap.backend.model.User;
import com.safetap.backend.repository.TransactionRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Rapid-fire transactions (+30) and unusually large amounts (+20).
 */
@Component
public class VelocityRule {

    static final int WINDOW_MINUTES = 5;
    static final int BURST_POINTS = 30;
    static final int LARGE_AMOUNT_POINTS = 20;

    private final TransactionRepository transactionRepository;

    public VelocityRule(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<RuleResult> evaluate(User user, TransactionRequest request, Instant now) {
        List<RuleResult> results = new ArrayList<>();

        // Earlier attempts in the window (the current one is not saved yet).
        long recent = transactionRepository.countByUserIdAndCreatedAtAfter(
                user.getId(), now.minus(WINDOW_MINUTES, ChronoUnit.MINUTES));
        if (recent >= 2) {
            results.add(new RuleResult(BURST_POINTS,
                    (recent + 1) + " transactions within " + WINDOW_MINUTES + " minutes"));
        }

        List<Transaction> completed =
                transactionRepository.findByUserIdAndStatus(user.getId(), TransactionStatus.COMPLETED);
        if (!completed.isEmpty()) {
            double average = completed.stream().mapToDouble(Transaction::getAmount).average().orElse(0);
            if (average > 0 && request.amount() > average * 3) {
                results.add(new RuleResult(LARGE_AMOUNT_POINTS,
                        String.format("Amount is %.1fx the usual average", request.amount() / average)));
            }
        }
        return results;
    }
}
