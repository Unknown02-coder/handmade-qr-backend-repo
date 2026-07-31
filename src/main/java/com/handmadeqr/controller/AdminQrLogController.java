package com.handmadeqr.controller;

import com.handmadeqr.dto.AdminQrDownloadLogResponse;
import com.handmadeqr.dto.AdminQrScanLogResponse;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.service.AdminQrLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminQrLogController {

    private final AdminQrLogService adminQrLogService;

    public AdminQrLogController(AdminQrLogService adminQrLogService) {
        this.adminQrLogService = adminQrLogService;
    }

    @GetMapping("/qr-scan-logs")
    public ResponseEntity<PageResponse<AdminQrScanLogResponse>> getScanLogs(
            @RequestParam(required = false) Long qrCodeId,
            @RequestParam(required = false) Long ownerUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adminQrLogService.getScanLogs(qrCodeId, ownerUserId, page, size));
    }

    @GetMapping("/qr-download-logs")
    public ResponseEntity<PageResponse<AdminQrDownloadLogResponse>> getDownloadLogs(
            @RequestParam(required = false) Long qrCodeId,
            @RequestParam(required = false) Long ownerUserId,
            @RequestParam(required = false) Long downloaderUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adminQrLogService.getDownloadLogs(
                qrCodeId,
                ownerUserId,
                downloaderUserId,
                page,
                size
        ));
    }
}
