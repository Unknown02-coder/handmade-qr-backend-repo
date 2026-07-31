package com.handmadeqr.dto;

import org.springframework.core.io.Resource;

public record FileDownload(
        Resource resource,
        String originalName,
        String fileType
) {
}
