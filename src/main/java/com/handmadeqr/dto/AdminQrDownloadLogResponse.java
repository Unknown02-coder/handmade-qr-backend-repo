package com.handmadeqr.dto;

import com.handmadeqr.entity.QrDownloadLog;
import java.time.LocalDateTime;

public record AdminQrDownloadLogResponse(
        Long downloadLogId,
        Long qrCodeId,
        String qrTitle,
        Long ownerUserId,
        String ownerEmail,
        String ownerNickname,
        Long downloaderUserId,
        String downloaderEmail,
        String downloaderNickname,
        LocalDateTime downloadedAt
) {
    public static AdminQrDownloadLogResponse from(QrDownloadLog downloadLog) {
        return new AdminQrDownloadLogResponse(
                downloadLog.getId(),
                downloadLog.getQrCode().getId(),
                downloadLog.getQrCode().getTitle(),
                downloadLog.getQrCode().getUser().getId(),
                downloadLog.getQrCode().getUser().getEmail(),
                downloadLog.getQrCode().getUser().getNickname(),
                downloadLog.getUser().getId(),
                downloadLog.getUser().getEmail(),
                downloadLog.getUser().getNickname(),
                downloadLog.getDownloadedAt()
        );
    }
}
