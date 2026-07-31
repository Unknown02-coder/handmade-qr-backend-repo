package com.handmadeqr.dto;

public record AdminDashboardResponse(
        long totalUserCount,
        long activeUserCount,
        long deletedUserCount,
        long totalQrCount,
        long activeQrCount,
        long deletedQrCount,
        long publicQrCount,
        long privateQrCount,
        long totalScanLogCount,
        long totalDownloadLogCount,
        long totalScanCount,
        long totalDownloadCount
) {
}
