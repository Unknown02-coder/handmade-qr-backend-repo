package com.handmadeqr.dto;

public record QrScanResponse(
        Long qrCodeId,
        int scanCount
) {
}
