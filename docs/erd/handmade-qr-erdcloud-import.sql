CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    INDEX idx_users_role (role),
    INDEX idx_users_status (status)
);

CREATE TABLE qr_codes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    qr_type VARCHAR(30) NOT NULL,
    content TEXT NOT NULL,
    description VARCHAR(500) NULL,
    is_public BOOLEAN NOT NULL DEFAULT FALSE,
    public_key VARCHAR(80) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    scan_count INT NOT NULL DEFAULT 0,
    download_count INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_qr_codes_public_key UNIQUE (public_key),
    CONSTRAINT fk_qr_codes_user_id FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_qr_codes_user_id (user_id),
    INDEX idx_qr_codes_type (qr_type),
    INDEX idx_qr_codes_status (status),
    INDEX idx_qr_codes_public (is_public),
    INDEX idx_qr_codes_created_at (created_at)
);

CREATE TABLE files (
    id BIGINT NOT NULL AUTO_INCREMENT,
    qr_code_id BIGINT NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_files_stored_name UNIQUE (stored_name),
    CONSTRAINT fk_files_qr_code_id FOREIGN KEY (qr_code_id) REFERENCES qr_codes(id),
    INDEX idx_files_qr_code_id (qr_code_id),
    INDEX idx_files_file_type (file_type)
);

CREATE TABLE refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL,
    expired_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_refresh_tokens_token UNIQUE (token),
    CONSTRAINT fk_refresh_tokens_user_id FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_refresh_tokens_user_id (user_id),
    INDEX idx_refresh_tokens_expired_at (expired_at)
);

CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    admin_user_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    target_type VARCHAR(30) NOT NULL,
    target_id BIGINT NOT NULL,
    description VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_audit_logs_admin_user_id FOREIGN KEY (admin_user_id) REFERENCES users(id),
    INDEX idx_audit_logs_admin_user_id (admin_user_id),
    INDEX idx_audit_logs_action (action),
    INDEX idx_audit_logs_target (target_type, target_id),
    INDEX idx_audit_logs_created_at (created_at)
);

CREATE TABLE qr_scan_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    qr_code_id BIGINT NOT NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(500) NULL,
    scanned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_qr_scan_logs_qr_code_id FOREIGN KEY (qr_code_id) REFERENCES qr_codes(id),
    INDEX idx_qr_scan_logs_qr_code_id (qr_code_id),
    INDEX idx_qr_scan_logs_scanned_at (scanned_at)
);

CREATE TABLE qr_download_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    qr_code_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    downloaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_qr_download_logs_qr_code_id FOREIGN KEY (qr_code_id) REFERENCES qr_codes(id),
    CONSTRAINT fk_qr_download_logs_user_id FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_qr_download_logs_qr_code_id (qr_code_id),
    INDEX idx_qr_download_logs_user_id (user_id),
    INDEX idx_qr_download_logs_downloaded_at (downloaded_at)
);
