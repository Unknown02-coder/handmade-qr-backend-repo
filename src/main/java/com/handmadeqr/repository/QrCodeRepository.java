package com.handmadeqr.repository;

import com.handmadeqr.entity.QrCode;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface QrCodeRepository extends JpaRepository<QrCode, Long>, JpaSpecificationExecutor<QrCode> {

    boolean existsByPublicKey(String publicKey);

    Page<QrCode> findByUserAndStatus(User user, QrCodeStatus status, Pageable pageable);

    Optional<QrCode> findByIdAndUserAndStatus(Long id, User user, QrCodeStatus status);

    Optional<QrCode> findByPublicKeyAndPublicQrAndStatus(String publicKey, boolean publicQr, QrCodeStatus status);

    long countByUserAndStatus(User user, QrCodeStatus status);

    long countByUserAndStatusAndPublicQr(User user, QrCodeStatus status, boolean publicQr);

    List<QrCode> findByUserAndStatusOrderByCreatedAtDesc(User user, QrCodeStatus status, Limit limit);

    long countByStatus(QrCodeStatus status);

    long countByStatusAndPublicQr(QrCodeStatus status, boolean publicQr);

    @Query("select coalesce(sum(q.scanCount), 0) from QrCode q where q.user = :user and q.status = :status")
    long sumScanCountByUserAndStatus(User user, QrCodeStatus status);

    @Query("select coalesce(sum(q.downloadCount), 0) from QrCode q where q.user = :user and q.status = :status")
    long sumDownloadCountByUserAndStatus(User user, QrCodeStatus status);

    @Query("select coalesce(sum(q.scanCount), 0) from QrCode q")
    long sumScanCount();

    @Query("select coalesce(sum(q.downloadCount), 0) from QrCode q")
    long sumDownloadCount();
}
