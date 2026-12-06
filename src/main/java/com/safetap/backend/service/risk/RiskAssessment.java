package com.safetap.backend.service.risk;

import com.safetap.backend.model.RiskLevel;

import java.util.List;

public record RiskAssessment(int score, RiskLevel level, List<String> reasons) {
}
