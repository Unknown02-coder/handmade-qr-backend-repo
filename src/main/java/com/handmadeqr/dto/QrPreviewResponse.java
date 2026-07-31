package com.handmadeqr.dto;

import com.handmadeqr.entity.QrType;

public record QrPreviewResponse(
        String title,
        String qrType,
        String action,
        String target,
        String content,
        boolean isPublic,
        boolean valid,
        String message
) {
    public static QrPreviewResponse valid(
            String title,
            QrType qrType,
            String target,
            String content,
            boolean isPublic
    ) {
        return new QrPreviewResponse(
                title,
                qrType.name(),
                resolveAction(qrType),
                target,
                content,
                isPublic,
                true,
                "QR content is valid."
        );
    }

    private static String resolveAction(QrType qrType) {
        return switch (qrType) {
            case URL -> "REDIRECT";
            case EMAIL -> "MAIL";
            case FILE_IMAGE -> "FILE";
            case TEXT, CONTACT, WIFI -> "DISPLAY";
        };
    }
}
