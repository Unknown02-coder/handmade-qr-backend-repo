package com.handmadeqr.controller;

import com.handmadeqr.dto.AdminQrCodeResponse;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.dto.QrCodeStatusUpdateRequest;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.User;
import com.handmadeqr.service.AdminQrCodeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/qr-codes")
public class AdminQrCodeController {

    private final AdminQrCodeService adminQrCodeService;

    public AdminQrCodeController(AdminQrCodeService adminQrCodeService) {
        this.adminQrCodeService = adminQrCodeService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<AdminQrCodeResponse>> getQrCodes(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) QrCodeStatus status,
            @RequestParam(required = false) Boolean isPublic,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adminQrCodeService.getQrCodes(keyword, status, isPublic, page, size));
    }

    @PatchMapping("/{qrCodeId}/status")
    public ResponseEntity<AdminQrCodeResponse> updateQrCodeStatus(
            @AuthenticationPrincipal User adminUser,
            @PathVariable Long qrCodeId,
            @Valid @RequestBody QrCodeStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(adminQrCodeService.updateQrCodeStatus(adminUser, qrCodeId, request));
    }
}
