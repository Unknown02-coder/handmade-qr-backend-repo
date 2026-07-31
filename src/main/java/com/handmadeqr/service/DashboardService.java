package com.handmadeqr.service;

import com.handmadeqr.dto.MyDashboardResponse;
import com.handmadeqr.dto.QrCodeResponse;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.User;
import com.handmadeqr.repository.QrCodeRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final QrCodeRepository qrCodeRepository;

    public DashboardService(QrCodeRepository qrCodeRepository) {
        this.qrCodeRepository = qrCodeRepository;
    }

    @Transactional(readOnly = true)
    public MyDashboardResponse getMyDashboard(User user) {
        long totalQrCount = qrCodeRepository.countByUserAndStatus(user, QrCodeStatus.ACTIVE);
        long publicQrCount = qrCodeRepository.countByUserAndStatusAndPublicQr(user, QrCodeStatus.ACTIVE, true);
        long privateQrCount = qrCodeRepository.countByUserAndStatusAndPublicQr(user, QrCodeStatus.ACTIVE, false);
        long totalScanCount = qrCodeRepository.sumScanCountByUserAndStatus(user, QrCodeStatus.ACTIVE);
        long totalDownloadCount = qrCodeRepository.sumDownloadCountByUserAndStatus(user, QrCodeStatus.ACTIVE);

        return new MyDashboardResponse(
                totalQrCount,
                publicQrCount,
                privateQrCount,
                totalScanCount,
                totalDownloadCount,
                qrCodeRepository.findByUserAndStatusOrderByCreatedAtDesc(user, QrCodeStatus.ACTIVE, Limit.of(5))
                        .stream()
                        .map(QrCodeResponse::from)
                        .toList()
        );
    }
}
