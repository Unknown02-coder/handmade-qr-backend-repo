package com.handmadeqr.dto;

import com.handmadeqr.entity.QrCode;
import java.time.LocalDateTime;

public record QrCodeResponse(
        Long qrCodeId,
        String title,
        String qrType,
        String content,
        String description,
        boolean isPublic,
        String publicKey,
        String status,
        int scanCount,
        int downloadCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static QrCodeResponse from(QrCode qrCode) {
        return new QrCodeResponse(
                qrCode.getId(),
                qrCode.getTitle(),
                qrCode.getQrType().name(),
                qrCode.getContent(),
                qrCode.getDescription(),
                qrCode.isPublicQr(),
                qrCode.getPublicKey(),
                qrCode.getStatus().name(),
                qrCode.getScanCount(),
                qrCode.getDownloadCount(),
                qrCode.getCreatedAt(),
                qrCode.getUpdatedAt()
        );
    }
}
