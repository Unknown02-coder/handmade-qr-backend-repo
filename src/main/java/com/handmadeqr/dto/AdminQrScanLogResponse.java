package com.handmadeqr.dto;

import com.handmadeqr.entity.QrScanLog;
import java.time.LocalDateTime;

public record AdminQrScanLogResponse(
        Long scanLogId,
        Long qrCodeId,
        String qrTitle,
        Long ownerUserId,
        String ownerEmail,
        String ownerNickname,
        String ipAddress,
        String userAgent,
        LocalDateTime scannedAt
) {
    public static AdminQrScanLogResponse from(QrScanLog scanLog) {
        return new AdminQrScanLogResponse(
                scanLog.getId(),
                scanLog.getQrCode().getId(),
                scanLog.getQrCode().getTitle(),
                scanLog.getQrCode().getUser().getId(),
                scanLog.getQrCode().getUser().getEmail(),
                scanLog.getQrCode().getUser().getNickname(),
                scanLog.getIpAddress(),
                scanLog.getUserAgent(),
                scanLog.getScannedAt()
        );
    }
}
