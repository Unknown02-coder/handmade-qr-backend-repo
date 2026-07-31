package com.handmadeqr.dto;

import com.handmadeqr.entity.User;

public record UserSummary(
        Long userId,
        String nickname,
        String role
) {
    public static UserSummary from(User user) {
        return new UserSummary(user.getId(), user.getNickname(), user.getRole().name());
    }
}
