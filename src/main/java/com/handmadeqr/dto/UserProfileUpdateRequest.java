package com.handmadeqr.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserProfileUpdateRequest(
        @NotBlank(message = "nickname is required")
        @Size(max = 50, message = "nickname must be 50 characters or less")
        String nickname
) {
}
