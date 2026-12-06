package com.safetap.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String phone,
        String pin,          // simulated: not checked
        String deviceId      // first login binds this as the trusted device
) {
}
