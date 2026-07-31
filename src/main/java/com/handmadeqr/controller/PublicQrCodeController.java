package com.handmadeqr.controller;

import com.handmadeqr.dto.QrCodeResponse;
import com.handmadeqr.dto.QrScanResponse;
import com.handmadeqr.dto.PublicQrResolveResponse;
import com.handmadeqr.service.PublicQrCodeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/qr-codes")
public class PublicQrCodeController {

    private final PublicQrCodeService publicQrCodeService;

    public PublicQrCodeController(PublicQrCodeService publicQrCodeService) {
        this.publicQrCodeService = publicQrCodeService;
    }

    @GetMapping("/{publicKey}")
    public ResponseEntity<QrCodeResponse> getPublicQrCode(@PathVariable String publicKey) {
        return ResponseEntity.ok(publicQrCodeService.getPublicQrCode(publicKey));
    }

    @PostMapping("/{publicKey}/scan")
    public ResponseEntity<QrScanResponse> recordScan(
            @PathVariable String publicKey,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(publicQrCodeService.recordScan(
                publicKey,
                resolveClientIp(request),
                request.getHeader("User-Agent")
        ));
    }

    @GetMapping("/{publicKey}/resolve")
    public ResponseEntity<PublicQrResolveResponse> resolvePublicQrCode(
            @PathVariable String publicKey,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(publicQrCodeService.resolvePublicQrCode(
                publicKey,
                resolveClientIp(request),
                request.getHeader("User-Agent")
        ));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
