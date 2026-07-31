package com.handmadeqr.dto;

import com.handmadeqr.entity.QrCode;
import java.time.LocalDateTime;

public record AdminQrCodeResponse(
        Long qrCodeId,
        Long userId,
        String userEmail,
        String userNickname,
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
    public static AdminQrCodeResponse from(QrCode qrCode) {
        return new AdminQrCodeResponse(
                qrCode.getId(),
                qrCode.getUser().getId(),
                qrCode.getUser().getEmail(),
                qrCode.getUser().getNickname(),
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
