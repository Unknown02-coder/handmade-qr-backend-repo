package com.handmadeqr.service;

import com.handmadeqr.dto.AdminFileResponse;
import com.handmadeqr.dto.FileDownload;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.entity.QrFile;
import com.handmadeqr.entity.User;
import com.handmadeqr.repository.QrFileRepository;
import jakarta.persistence.criteria.Predicate;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminFileService {

    private final QrFileRepository qrFileRepository;
    private final AuditLogService auditLogService;

    public AdminFileService(QrFileRepository qrFileRepository, AuditLogService auditLogService) {
        this.qrFileRepository = qrFileRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminFileResponse> getFiles(
            String keyword,
            Long qrCodeId,
            Long ownerUserId,
            String fileType,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return PageResponse.from(qrFileRepository.findAll(filterBy(keyword, qrCodeId, ownerUserId, fileType), pageRequest)
                .map(AdminFileResponse::from));
    }

    @Transactional(readOnly = true)
    public FileDownload downloadFile(Long fileId) {
        QrFile file = findFile(fileId);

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
    public void deleteFile(User adminUser, Long fileId) {
        QrFile file = findFile(fileId);
        Long targetQrCodeId = file.getQrCode().getId();
        String originalName = file.getOriginalName();

        try {
            Path filePath = Paths.get(file.getFilePath()).toAbsolutePath().normalize();
            Files.deleteIfExists(filePath);
            qrFileRepository.delete(file);
            auditLogService.record(
                    adminUser,
                    "FILE_DELETE",
                    "FILE",
                    fileId,
                    "Deleted file " + originalName + " from QR code " + targetQrCodeId
            );
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete file.");
        }
    }

    private QrFile findFile(Long fileId) {
        return qrFileRepository.findById(fileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found."));
    }

    private Specification<QrFile> filterBy(String keyword, Long qrCodeId, Long ownerUserId, String fileType) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String likeKeyword = "%" + keyword.toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("originalName")), likeKeyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("storedName")), likeKeyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("qrCode").get("title")), likeKeyword)
                ));
            }

            if (qrCodeId != null) {
                predicates.add(criteriaBuilder.equal(root.get("qrCode").get("id"), qrCodeId));
            }

            if (ownerUserId != null) {
                predicates.add(criteriaBuilder.equal(root.get("qrCode").get("user").get("id"), ownerUserId));
            }

            if (fileType != null && !fileType.isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("fileType"), fileType));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
