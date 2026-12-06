package com.safetap.backend.dto;

public record UserResponse(
        Long userId,
        String name,
        String phone,
        double balance
) {
}
