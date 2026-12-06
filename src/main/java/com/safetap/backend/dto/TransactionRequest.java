package com.safetap.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TransactionRequest(
        @NotNull Long userId,
        @NotNull @Positive Double amount,
        @NotBlank String recipient,
        @NotNull @Valid SignalsDto signals
) {
}
