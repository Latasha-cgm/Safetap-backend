package com.safetap.backend.service.risk;

/** One fired rule: how many points it adds and a human-readable reason. */
public record RuleResult(int points, String reason) {
}
