package com.safetap.backend.service.risk;

import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.model.RiskLevel;
import com.safetap.backend.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Sums the rule scores (capped at 100) and maps the total to a risk level.
 */
@Service
public class RiskScoringService {

    private final VelocityRule velocityRule;
    private final GeoRule geoRule;
    private final DeviceRule deviceRule;
    private final int mediumThreshold;
    private final int highThreshold;

    public RiskScoringService(VelocityRule velocityRule,
                              GeoRule geoRule,
                              DeviceRule deviceRule,
                              @Value("${safetap.risk.medium-threshold:30}") int mediumThreshold,
                              @Value("${safetap.risk.high-threshold:70}") int highThreshold) {
        this.velocityRule = velocityRule;
        this.geoRule = geoRule;
        this.deviceRule = deviceRule;
        this.mediumThreshold = mediumThreshold;
        this.highThreshold = highThreshold;
    }

    public RiskAssessment assess(User user, TransactionRequest request, Instant now) {
        List<RuleResult> results = new ArrayList<>();
        results.addAll(velocityRule.evaluate(user, request, now));
        results.addAll(geoRule.evaluate(user, request));
        results.addAll(deviceRule.evaluate(user, request));

        int score = Math.min(100, results.stream().mapToInt(RuleResult::points).sum());
        List<String> reasons = results.stream().map(RuleResult::reason).toList();

        RiskLevel level;
        if (score >= highThreshold) {
            level = RiskLevel.HIGH;
        } else if (score >= mediumThreshold) {
            level = RiskLevel.MEDIUM;
        } else {
            level = RiskLevel.LOW;
        }
        return new RiskAssessment(score, level, reasons);
    }
}
