package com.handmadeqr.dto;

import com.handmadeqr.entity.QrType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QrCodeUpdateRequest(
        @NotBlank(message = "title is required")
        @Size(max = 100, message = "title must be 100 characters or less")
        String title,

        @NotNull(message = "qrType is required")
        QrType qrType,

        @NotBlank(message = "content is required")
        String content,

        @Size(max = 500, message = "description must be 500 characters or less")
        String description,

        boolean isPublic
) {
}
