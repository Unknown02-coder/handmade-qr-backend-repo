package com.handmadeqr.service;

import com.handmadeqr.dto.AuditLogResponse;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.entity.AuditLog;
import com.handmadeqr.entity.User;
import com.handmadeqr.repository.AuditLogRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(User adminUser, String action, String targetType, Long targetId, String description) {
        auditLogRepository.save(new AuditLog(adminUser, action, targetType, targetId, description));
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> getAuditLogs(
            String action,
            String targetType,
            Long targetId,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return PageResponse.from(auditLogRepository.findAll(filterBy(action, targetType, targetId), pageRequest)
                .map(AuditLogResponse::from));
    }

    private Specification<AuditLog> filterBy(String action, String targetType, Long targetId) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (action != null && !action.isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("action"), action));
            }

            if (targetType != null && !targetType.isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("targetType"), targetType));
            }

            if (targetId != null) {
                predicates.add(criteriaBuilder.equal(root.get("targetId"), targetId));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
