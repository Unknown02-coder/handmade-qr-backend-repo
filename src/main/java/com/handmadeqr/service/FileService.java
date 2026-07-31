package com.handmadeqr.service;

import com.handmadeqr.dto.FileDownload;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.QrFile;
import com.handmadeqr.entity.User;
import com.handmadeqr.repository.QrFileRepository;
import java.net.MalformedURLException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FileService {

    private final QrFileRepository qrFileRepository;

    public FileService(QrFileRepository qrFileRepository) {
        this.qrFileRepository = qrFileRepository;
    }

    @Transactional(readOnly = true)
    public FileDownload downloadFile(User user, Long fileId) {
        QrFile file = qrFileRepository.findById(fileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found."));

        validateFileOwner(user, file);

        try {
            Path filePath = Paths.get(file.getFilePath()).toAbsolutePath().normalize();
            if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stored file not found.");
            }

            Resource resource = new UrlResource(filePath.toUri());
            return new FileDownload(resource, file.getOriginalName(), file.getFileType());
        } catch (MalformedURLException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to load file.");
        }
    }

    @Transactional
    public void deleteFile(User user, Long fileId) {
        QrFile file = qrFileRepository.findById(fileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found."));

        validateFileOwner(user, file);

        try {
            Path filePath = Paths.get(file.getFilePath()).toAbsolutePath().normalize();
            Files.deleteIfExists(filePath);
            qrFileRepository.delete(file);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete file.");
        }
    }

    private void validateFileOwner(User user, QrFile file) {
        if (!file.getQrCode().getUser().getId().equals(user.getId())
                || file.getQrCode().getStatus() != QrCodeStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found.");
        }
    }
}
