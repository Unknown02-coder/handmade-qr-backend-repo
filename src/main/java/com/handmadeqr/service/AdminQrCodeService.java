package com.handmadeqr.service;

import com.handmadeqr.dto.AdminQrCodeResponse;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.dto.QrCodeStatusUpdateRequest;
import com.handmadeqr.entity.QrCode;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.User;
import com.handmadeqr.repository.QrCodeRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminQrCodeService {

    private final QrCodeRepository qrCodeRepository;
    private final AuditLogService auditLogService;

    public AdminQrCodeService(QrCodeRepository qrCodeRepository, AuditLogService auditLogService) {
        this.qrCodeRepository = qrCodeRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminQrCodeResponse> getQrCodes(
            String keyword,
            QrCodeStatus status,
            Boolean isPublic,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return PageResponse.from(qrCodeRepository.findAll(filterBy(keyword, status, isPublic), pageRequest)
                .map(AdminQrCodeResponse::from));
    }

    @Transactional
    public AdminQrCodeResponse updateQrCodeStatus(User adminUser, Long qrCodeId, QrCodeStatusUpdateRequest request) {
        QrCode qrCode = qrCodeRepository.findById(qrCodeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        qrCode.updateStatus(request.status());
        auditLogService.record(
                adminUser,
                "QR_STATUS_UPDATE",
                "QR_CODE",
                qrCode.getId(),
                "Changed QR code status to " + request.status()
        );

        return AdminQrCodeResponse.from(qrCode);
    }

    private Specification<QrCode> filterBy(String keyword, QrCodeStatus status, Boolean isPublic) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String likeKeyword = "%" + keyword.toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), likeKeyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("content")), likeKeyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("user").get("email")), likeKeyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("user").get("nickname")), likeKeyword)
                ));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            if (isPublic != null) {
                predicates.add(criteriaBuilder.equal(root.get("publicQr"), isPublic));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
