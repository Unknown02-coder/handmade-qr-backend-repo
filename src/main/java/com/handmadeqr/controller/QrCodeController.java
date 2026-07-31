package com.handmadeqr.controller;

import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.dto.QrCodeCreateRequest;
import com.handmadeqr.dto.QrCodeResponse;
import com.handmadeqr.dto.QrCodeUpdateRequest;
import com.handmadeqr.dto.QrDownloadResponse;
import com.handmadeqr.dto.QrFileResponse;
import com.handmadeqr.dto.QrImageDownload;
import com.handmadeqr.dto.QrPreviewResponse;
import com.handmadeqr.dto.QrScanLogResponse;
import com.handmadeqr.entity.User;
import com.handmadeqr.service.QrCodeService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/qr-codes")
public class QrCodeController {

    private final QrCodeService qrCodeService;

    public QrCodeController(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    @PostMapping("/preview")
    public ResponseEntity<QrPreviewResponse> previewQrCode(
            @Valid @RequestBody QrCodeCreateRequest request
    ) {
        return ResponseEntity.ok(qrCodeService.previewQrCode(request));
    }

    @PostMapping
    public ResponseEntity<QrCodeResponse> createQrCode(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody QrCodeCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(qrCodeService.createQrCode(user, request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<QrCodeResponse>> getMyQrCodes(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(qrCodeService.getMyQrCodes(user, page, size));
    }

    @GetMapping("/{qrCodeId}")
    public ResponseEntity<QrCodeResponse> getMyQrCode(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId
    ) {
        return ResponseEntity.ok(qrCodeService.getMyQrCode(user, qrCodeId));
    }

    @PatchMapping("/{qrCodeId}")
    public ResponseEntity<QrCodeResponse> updateMyQrCode(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId,
            @Valid @RequestBody QrCodeUpdateRequest request
    ) {
        return ResponseEntity.ok(qrCodeService.updateMyQrCode(user, qrCodeId, request));
    }

    @DeleteMapping("/{qrCodeId}")
    public ResponseEntity<Void> deleteMyQrCode(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId
    ) {
        qrCodeService.deleteMyQrCode(user, qrCodeId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{qrCodeId}/download")
    public ResponseEntity<QrDownloadResponse> recordDownload(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId
    ) {
        return ResponseEntity.ok(qrCodeService.recordDownload(user, qrCodeId));
    }

    @GetMapping("/{qrCodeId}/image")
    public ResponseEntity<byte[]> downloadQrImage(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId,
            HttpServletRequest request
    ) {
        QrImageDownload download = qrCodeService.downloadQrImage(user, qrCodeId, resolvePublicBaseUrl(request));
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(download.filename())
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(download.bytes());
    }

    @PostMapping("/{qrCodeId}/files")
    public ResponseEntity<QrFileResponse> uploadFile(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(qrCodeService.uploadFile(user, qrCodeId, file));
    }

    @GetMapping("/{qrCodeId}/files")
    public ResponseEntity<List<QrFileResponse>> getMyQrFiles(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId
    ) {
        return ResponseEntity.ok(qrCodeService.getMyQrFiles(user, qrCodeId));
    }

    @GetMapping("/{qrCodeId}/scan-logs")
    public ResponseEntity<PageResponse<QrScanLogResponse>> getMyQrScanLogs(
            @AuthenticationPrincipal User user,
            @PathVariable Long qrCodeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(qrCodeService.getMyQrScanLogs(user, qrCodeId, page, size));
    }

    private String resolvePublicBaseUrl(HttpServletRequest request) {
        String scheme = request.getHeader("X-Forwarded-Proto");
        if (scheme == null || scheme.isBlank()) {
            scheme = request.getScheme();
        }

        String host = request.getHeader("X-Forwarded-Host");
        if (host == null || host.isBlank()) {
            host = request.getServerName() + ":" + request.getServerPort();
        }

        return scheme + "://" + host;
    }
}
