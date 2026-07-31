package com.handmadeqr.service;

import com.handmadeqr.dto.AdminUserResponse;
import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.dto.UserStatusUpdateRequest;
import com.handmadeqr.entity.User;
import com.handmadeqr.entity.UserStatus;
import com.handmadeqr.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public AdminUserService(UserRepository userRepository, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> getUsers(String keyword, UserStatus status, int page, int size) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<AdminUserResponse> users = findUsers(keyword, status, pageRequest)
                .map(AdminUserResponse::from);

        return PageResponse.from(users);
    }

    @Transactional
    public AdminUserResponse updateUserStatus(User adminUser, Long userId, UserStatusUpdateRequest request) {
        if (adminUser.getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin cannot change own status.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        user.updateStatus(request.status());
        auditLogService.record(
                adminUser,
                "USER_STATUS_UPDATE",
                "USER",
                user.getId(),
                "Changed user status to " + request.status()
        );

        return AdminUserResponse.from(user);
    }

    private Page<com.handmadeqr.entity.User> findUsers(String keyword, UserStatus status, PageRequest pageRequest) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if (hasKeyword && status != null) {
            return userRepository.findByStatusAndEmailContainingIgnoreCaseOrStatusAndNicknameContainingIgnoreCase(
                    status,
                    keyword,
                    status,
                    keyword,
                    pageRequest
            );
        }

        if (hasKeyword) {
            return userRepository.findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase(
                    keyword,
                    keyword,
                    pageRequest
            );
        }

        if (status != null) {
            return userRepository.findByStatus(status, pageRequest);
        }

        return userRepository.findAll(pageRequest);
    }
}
