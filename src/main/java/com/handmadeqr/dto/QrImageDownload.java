package com.handmadeqr.dto;

public record QrImageDownload(
        byte[] bytes,
        String filename
) {
}
