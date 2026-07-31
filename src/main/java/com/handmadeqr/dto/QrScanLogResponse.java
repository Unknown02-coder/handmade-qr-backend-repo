package com.handmadeqr.dto;

import com.handmadeqr.entity.QrScanLog;
import java.time.LocalDateTime;

public record QrScanLogResponse(
        Long scanLogId,
        String ipAddress,
        String userAgent,
        LocalDateTime scannedAt
) {
    public static QrScanLogResponse from(QrScanLog scanLog) {
        return new QrScanLogResponse(
                scanLog.getId(),
                scanLog.getIpAddress(),
                scanLog.getUserAgent(),
                scanLog.getScannedAt()
        );
    }
}
