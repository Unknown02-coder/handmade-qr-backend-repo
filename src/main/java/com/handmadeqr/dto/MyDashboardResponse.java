package com.handmadeqr.dto;

import java.util.List;

public record MyDashboardResponse(
        long totalQrCount,
        long publicQrCount,
        long privateQrCount,
        long totalScanCount,
        long totalDownloadCount,
        List<QrCodeResponse> recentQrCodes
) {
}
