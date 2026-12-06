package com.safetap.backend.dto;

/** Signals collected on the phone and sent with every transaction. */
public record SignalsDto(
        String deviceId,
        Double latitude,
        Double longitude,
        Double motionVariance   // optional, not used in scoring yet
) {
}
