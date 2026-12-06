package com.safetap.backend.dto;

import com.safetap.backend.model.RiskLevel;
import com.safetap.backend.model.TransactionStatus;

import java.util.List;

public record RiskResponse(
        Long transactionId,
        int score,
        RiskLevel level,
        TransactionStatus status,
        List<String> reasons
) {
}
