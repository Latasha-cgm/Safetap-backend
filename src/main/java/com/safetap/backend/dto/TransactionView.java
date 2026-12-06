package com.safetap.backend.dto;

import com.safetap.backend.model.RiskLevel;
import com.safetap.backend.model.TransactionStatus;

import java.time.Instant;
import java.util.List;

public record TransactionView(
        Long id,
        Long userId,
        double amount,
        String recipient,
        Instant createdAt,
        Double latitude,
        Double longitude,
        String deviceId,
        int riskScore,
        RiskLevel riskLevel,
        TransactionStatus status,
        List<String> reasons
) {
}
