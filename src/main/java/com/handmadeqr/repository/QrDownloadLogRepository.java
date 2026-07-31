package com.handmadeqr.repository;

import com.handmadeqr.entity.QrDownloadLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface QrDownloadLogRepository extends JpaRepository<QrDownloadLog, Long>, JpaSpecificationExecutor<QrDownloadLog> {
}
