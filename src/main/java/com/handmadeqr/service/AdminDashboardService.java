package com.handmadeqr.service;

import com.handmadeqr.dto.AdminDashboardResponse;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.UserStatus;
import com.handmadeqr.repository.QrCodeRepository;
import com.handmadeqr.repository.QrDownloadLogRepository;
import com.handmadeqr.repository.QrScanLogRepository;
import com.handmadeqr.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final QrCodeRepository qrCodeRepository;
    private final QrScanLogRepository qrScanLogRepository;
    private final QrDownloadLogRepository qrDownloadLogRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            QrCodeRepository qrCodeRepository,
            QrScanLogRepository qrScanLogRepository,
            QrDownloadLogRepository qrDownloadLogRepository
    ) {
        this.userRepository = userRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.qrScanLogRepository = qrScanLogRepository;
        this.qrDownloadLogRepository = qrDownloadLogRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        long activeQrCount = qrCodeRepository.countByStatus(QrCodeStatus.ACTIVE);
        long deletedQrCount = qrCodeRepository.countByStatus(QrCodeStatus.DELETED);

        return new AdminDashboardResponse(
                userRepository.count(),
                userRepository.countByStatus(UserStatus.ACTIVE),
                userRepository.countByStatus(UserStatus.DELETED),
                qrCodeRepository.count(),
                activeQrCount,
                deletedQrCount,
                qrCodeRepository.countByStatusAndPublicQr(QrCodeStatus.ACTIVE, true),
                qrCodeRepository.countByStatusAndPublicQr(QrCodeStatus.ACTIVE, false),
                qrScanLogRepository.count(),
                qrDownloadLogRepository.count(),
                qrCodeRepository.sumScanCount(),
                qrCodeRepository.sumDownloadCount()
        );
    }
}
