package com.handmadeqr.dto;

import com.handmadeqr.entity.QrFile;
import java.time.LocalDateTime;

public record AdminFileResponse(
        Long fileId,
        Long qrCodeId,
        String qrTitle,
        Long ownerUserId,
        String ownerEmail,
        String ownerNickname,
        String originalName,
        String storedName,
        String fileType,
        long fileSize,
        LocalDateTime createdAt
) {
    public static AdminFileResponse from(QrFile file) {
        return new AdminFileResponse(
                file.getId(),
                file.getQrCode().getId(),
                file.getQrCode().getTitle(),
                file.getQrCode().getUser().getId(),
                file.getQrCode().getUser().getEmail(),
                file.getQrCode().getUser().getNickname(),
                file.getOriginalName(),
                file.getStoredName(),
                file.getFileType(),
                file.getFileSize(),
                file.getCreatedAt()
        );
    }
}
