package com.handmadeqr.dto;

import com.handmadeqr.entity.QrCodeStatus;
import jakarta.validation.constraints.NotNull;

public record QrCodeStatusUpdateRequest(
        @NotNull(message = "status is required")
        QrCodeStatus status
) {
}
