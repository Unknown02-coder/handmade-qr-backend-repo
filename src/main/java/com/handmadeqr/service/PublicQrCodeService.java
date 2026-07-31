package com.handmadeqr.service;

import com.handmadeqr.dto.QrCodeResponse;
import com.handmadeqr.dto.QrScanResponse;
import com.handmadeqr.dto.PublicQrResolveResponse;
import com.handmadeqr.entity.QrCode;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.QrScanLog;
import com.handmadeqr.repository.QrCodeRepository;
import com.handmadeqr.repository.QrScanLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PublicQrCodeService {

    private final QrCodeRepository qrCodeRepository;
    private final QrScanLogRepository qrScanLogRepository;

    public PublicQrCodeService(QrCodeRepository qrCodeRepository, QrScanLogRepository qrScanLogRepository) {
        this.qrCodeRepository = qrCodeRepository;
        this.qrScanLogRepository = qrScanLogRepository;
    }

    @Transactional(readOnly = true)
    public QrCodeResponse getPublicQrCode(String publicKey) {
        QrCode qrCode = qrCodeRepository
                .findByPublicKeyAndPublicQrAndStatus(publicKey, true, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Public QR code not found."));

        return QrCodeResponse.from(qrCode);
    }

    @Transactional
    public QrScanResponse recordScan(String publicKey, String ipAddress, String userAgent) {
        QrCode qrCode = recordScanLog(publicKey, ipAddress, userAgent);

        return new QrScanResponse(qrCode.getId(), qrCode.getScanCount());
    }

    @Transactional
    public PublicQrResolveResponse resolvePublicQrCode(String publicKey, String ipAddress, String userAgent) {
        QrCode qrCode = recordScanLog(publicKey, ipAddress, userAgent);

        return PublicQrResolveResponse.from(qrCode);
    }

    private QrCode recordScanLog(String publicKey, String ipAddress, String userAgent) {
        QrCode qrCode = qrCodeRepository
                .findByPublicKeyAndPublicQrAndStatus(publicKey, true, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Public QR code not found."));

        qrCode.increaseScanCount();
        qrScanLogRepository.save(new QrScanLog(qrCode, ipAddress, truncate(userAgent, 500)));

        return qrCode;
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
