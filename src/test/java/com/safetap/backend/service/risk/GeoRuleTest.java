package com.safetap.backend.service.risk;

import com.safetap.backend.dto.SignalsDto;
import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeoRuleTest {

    private final GeoRule rule = new GeoRule();

    private User nairobiUser() {
        return new User("Test", "0700000000", 1000, -1.2921, 36.8219);
    }

    private TransactionRequest at(double lat, double lng) {
        return new TransactionRequest(1L, 500.0, "Shop", new SignalsDto("dev", lat, lng, null));
    }

    private int total(List<RuleResult> results) {
        return results.stream().mapToInt(RuleResult::points).sum();
    }

    @Test
    void sameLocationScoresZero() {
        assertEquals(0, total(rule.evaluate(nairobiUser(), at(-1.2921, 36.8219))));
    }

    @Test
    void nairobiToMombasaScoresMax() {
        assertEquals(30, total(rule.evaluate(nairobiUser(), at(-4.0435, 39.6682))));
    }
}
