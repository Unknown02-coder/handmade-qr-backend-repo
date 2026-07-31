package com.handmadeqr.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UserSummary user
) {
}
