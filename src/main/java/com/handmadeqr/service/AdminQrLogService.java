package com.handmadeqr.service;

import com.handmadeqr.dto.AdminQrDownloadLogResponse;
import com.handmadeqr.dto.AdminQrScanLogResponse;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.entity.QrDownloadLog;
import com.handmadeqr.entity.QrScanLog;
import com.handmadeqr.repository.QrDownloadLogRepository;
import com.handmadeqr.repository.QrScanLogRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminQrLogService {

    private final QrScanLogRepository qrScanLogRepository;
    private final QrDownloadLogRepository qrDownloadLogRepository;

    public AdminQrLogService(
            QrScanLogRepository qrScanLogRepository,
            QrDownloadLogRepository qrDownloadLogRepository
    ) {
        this.qrScanLogRepository = qrScanLogRepository;
        this.qrDownloadLogRepository = qrDownloadLogRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminQrScanLogResponse> getScanLogs(Long qrCodeId, Long ownerUserId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "scannedAt")
        );

        return PageResponse.from(qrScanLogRepository.findAll(scanLogFilter(qrCodeId, ownerUserId), pageRequest)
                .map(AdminQrScanLogResponse::from));
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminQrDownloadLogResponse> getDownloadLogs(
            Long qrCodeId,
            Long ownerUserId,
            Long downloaderUserId,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "downloadedAt")
        );

        return PageResponse.from(qrDownloadLogRepository
                .findAll(downloadLogFilter(qrCodeId, ownerUserId, downloaderUserId), pageRequest)
                .map(AdminQrDownloadLogResponse::from));
    }

    private Specification<QrScanLog> scanLogFilter(Long qrCodeId, Long ownerUserId) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (qrCodeId != null) {
                predicates.add(criteriaBuilder.equal(root.get("qrCode").get("id"), qrCodeId));
            }

            if (ownerUserId != null) {
                predicates.add(criteriaBuilder.equal(root.get("qrCode").get("user").get("id"), ownerUserId));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Specification<QrDownloadLog> downloadLogFilter(Long qrCodeId, Long ownerUserId, Long downloaderUserId) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (qrCodeId != null) {
                predicates.add(criteriaBuilder.equal(root.get("qrCode").get("id"), qrCodeId));
            }

            if (ownerUserId != null) {
                predicates.add(criteriaBuilder.equal(root.get("qrCode").get("user").get("id"), ownerUserId));
            }

            if (downloaderUserId != null) {
                predicates.add(criteriaBuilder.equal(root.get("user").get("id"), downloaderUserId));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
