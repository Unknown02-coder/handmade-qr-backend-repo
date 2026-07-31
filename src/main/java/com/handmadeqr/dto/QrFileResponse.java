package com.handmadeqr.dto;

import com.handmadeqr.entity.QrFile;
import java.time.LocalDateTime;

public record QrFileResponse(
        Long fileId,
        String originalName,
        String storedName,
        String filePath,
        String fileType,
        long fileSize,
        LocalDateTime createdAt
) {
    public static QrFileResponse from(QrFile file) {
        return new QrFileResponse(
                file.getId(),
                file.getOriginalName(),
                file.getStoredName(),
                file.getFilePath(),
                file.getFileType(),
                file.getFileSize(),
                file.getCreatedAt()
        );
    }
}
