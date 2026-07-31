package com.handmadeqr.dto;

import com.handmadeqr.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UserStatusUpdateRequest(
        @NotNull(message = "status is required")
        UserStatus status
) {
}
