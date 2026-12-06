package com.safetap.backend.service.risk;

import com.safetap.backend.dto.SignalsDto;
import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.model.TransactionStatus;
import com.safetap.backend.model.User;
import com.safetap.backend.repository.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VelocityRuleTest {

    private int total(List<RuleResult> results) {
        return results.stream().mapToInt(RuleResult::points).sum();
    }

    @Test
    void burstOfTransactionsScoresThirty() {
        TransactionRepository repo = mock(TransactionRepository.class);
        when(repo.countByUserIdAndCreatedAtAfter(eq(1L), any())).thenReturn(2L);
        when(repo.findByUserIdAndStatus(1L, TransactionStatus.COMPLETED)).thenReturn(List.of());

        User user = new User("Test", "0700000000", 1000, -1.29, 36.82);
        user.setId(1L);
        TransactionRequest request =
                new TransactionRequest(1L, 500.0, "Shop", new SignalsDto("dev", -1.29, 36.82, null));

        assertEquals(30, total(new VelocityRule(repo).evaluate(user, request, Instant.now())));
    }

    @Test
    void quietUserScoresZero() {
        TransactionRepository repo = mock(TransactionRepository.class);
        when(repo.countByUserIdAndCreatedAtAfter(eq(1L), any())).thenReturn(0L);
        when(repo.findByUserIdAndStatus(1L, TransactionStatus.COMPLETED)).thenReturn(List.of());

        User user = new User("Test", "0700000000", 1000, -1.29, 36.82);
        user.setId(1L);
        TransactionRequest request =
                new TransactionRequest(1L, 500.0, "Shop", new SignalsDto("dev", -1.29, 36.82, null));

        assertEquals(0, total(new VelocityRule(repo).evaluate(user, request, Instant.now())));
    }
}
