package com.handmadeqr.controller;

import com.handmadeqr.dto.AdminFileResponse;
import com.handmadeqr.dto.FileDownload;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.entity.User;
import com.handmadeqr.service.AdminFileService;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/files")
public class AdminFileController {

    private final AdminFileService adminFileService;

    public AdminFileController(AdminFileService adminFileService) {
        this.adminFileService = adminFileService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<AdminFileResponse>> getFiles(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long qrCodeId,
            @RequestParam(required = false) Long ownerUserId,
            @RequestParam(required = false) String fileType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adminFileService.getFiles(keyword, qrCodeId, ownerUserId, fileType, page, size));
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<?> downloadFile(@PathVariable Long fileId) {
        FileDownload download = adminFileService.downloadFile(fileId);
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(download.originalName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.fileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(download.resource());
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(
            @AuthenticationPrincipal User adminUser,
            @PathVariable Long fileId
    ) {
        adminFileService.deleteFile(adminUser, fileId);
        return ResponseEntity.noContent().build();
    }
}
