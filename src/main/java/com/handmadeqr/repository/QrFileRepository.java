package com.handmadeqr.repository;

import com.handmadeqr.entity.QrCode;
import com.handmadeqr.entity.QrFile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface QrFileRepository extends JpaRepository<QrFile, Long>, JpaSpecificationExecutor<QrFile> {

    boolean existsByStoredName(String storedName);

    List<QrFile> findByQrCodeOrderByCreatedAtDesc(QrCode qrCode);
}
