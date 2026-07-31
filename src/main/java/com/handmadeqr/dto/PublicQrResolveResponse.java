package com.handmadeqr.dto;

import com.handmadeqr.entity.QrCode;
import java.time.LocalDateTime;

public record PublicQrResolveResponse(
        Long qrCodeId,
        String title,
        String qrType,
        String action,
        String target,
        String content,
        int scanCount,
        LocalDateTime resolvedAt
) {
    public static PublicQrResolveResponse from(QrCode qrCode) {
        return new PublicQrResolveResponse(
                qrCode.getId(),
                qrCode.getTitle(),
                qrCode.getQrType().name(),
                resolveAction(qrCode),
                resolveTarget(qrCode),
                qrCode.getContent(),
                qrCode.getScanCount(),
                LocalDateTime.now()
        );
    }

    private static String resolveAction(QrCode qrCode) {
        return switch (qrCode.getQrType()) {
            case URL -> "REDIRECT";
            case EMAIL -> "MAIL";
            case FILE_IMAGE -> "FILE";
            case TEXT, CONTACT, WIFI -> "DISPLAY";
        };
    }

    private static String resolveTarget(QrCode qrCode) {
        return switch (qrCode.getQrType()) {
            case URL -> qrCode.getContent();
            case EMAIL -> "mailto:" + qrCode.getContent();
            default -> null;
        };
    }
}
