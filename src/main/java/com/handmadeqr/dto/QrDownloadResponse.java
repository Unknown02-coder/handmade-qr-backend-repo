package com.handmadeqr.dto;

public record QrDownloadResponse(
        Long qrCodeId,
        int downloadCount
) {
}
