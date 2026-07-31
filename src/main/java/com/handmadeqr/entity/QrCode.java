package com.handmadeqr.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "qr_codes")
public class QrCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private QrType qrType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 500)
    private String description;

    @Column(name = "is_public", nullable = false)
    private boolean publicQr;

    @Column(nullable = false, unique = true, length = 80)
    private String publicKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QrCodeStatus status = QrCodeStatus.ACTIVE;

    @Column(nullable = false)
    private int scanCount;

    @Column(nullable = false)
    private int downloadCount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected QrCode() {
    }

    public QrCode(
            User user,
            String title,
            QrType qrType,
            String content,
            String description,
            boolean publicQr,
            String publicKey
    ) {
        this.user = user;
        this.title = title;
        this.qrType = qrType;
        this.content = content;
        this.description = description;
        this.publicQr = publicQr;
        this.publicKey = publicKey;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public QrType getQrType() {
        return qrType;
    }

    public String getContent() {
        return content;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPublicQr() {
        return publicQr;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public QrCodeStatus getStatus() {
        return status;
    }

    public int getScanCount() {
        return scanCount;
    }

    public int getDownloadCount() {
        return downloadCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public User getUser() {
        return user;
    }

    public void update(
            String title,
            QrType qrType,
            String content,
            String description,
            boolean publicQr
    ) {
        this.title = title;
        this.qrType = qrType;
        this.content = content;
        this.description = description;
        this.publicQr = publicQr;
    }

    public void delete() {
        status = QrCodeStatus.DELETED;
    }

    public void updateStatus(QrCodeStatus status) {
        this.status = status;
    }

    public void increaseScanCount() {
        scanCount++;
    }

    public void increaseDownloadCount() {
        downloadCount++;
    }
}
