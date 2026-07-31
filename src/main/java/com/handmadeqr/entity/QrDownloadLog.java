package com.handmadeqr.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "qr_download_logs")
public class QrDownloadLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_code_id", nullable = false)
    private QrCode qrCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime downloadedAt;

    protected QrDownloadLog() {
    }

    public QrDownloadLog(QrCode qrCode, User user) {
        this.qrCode = qrCode;
        this.user = user;
    }

    @PrePersist
    void onCreate() {
        downloadedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public QrCode getQrCode() {
        return qrCode;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getDownloadedAt() {
        return downloadedAt;
    }
}
