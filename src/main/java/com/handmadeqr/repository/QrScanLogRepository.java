package com.handmadeqr.repository;

import com.handmadeqr.entity.QrCode;
import com.handmadeqr.entity.QrScanLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface QrScanLogRepository extends JpaRepository<QrScanLog, Long>, JpaSpecificationExecutor<QrScanLog> {

    Page<QrScanLog> findByQrCode(QrCode qrCode, Pageable pageable);
}
