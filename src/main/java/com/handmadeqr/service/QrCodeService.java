package com.handmadeqr.service;

import com.handmadeqr.dto.PageResponse;
import com.handmadeqr.dto.QrCodeCreateRequest;
import com.handmadeqr.dto.QrCodeResponse;
import com.handmadeqr.dto.QrCodeUpdateRequest;
import com.handmadeqr.dto.QrDownloadResponse;
import com.handmadeqr.dto.QrFileResponse;
import com.handmadeqr.dto.QrImageDownload;
import com.handmadeqr.dto.QrPreviewResponse;
import com.handmadeqr.dto.QrScanLogResponse;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import com.handmadeqr.entity.QrCode;
import com.handmadeqr.entity.QrCodeStatus;
import com.handmadeqr.entity.QrDownloadLog;
import com.handmadeqr.entity.QrFile;
import com.handmadeqr.entity.User;
import com.handmadeqr.repository.QrDownloadLogRepository;
import com.handmadeqr.repository.QrFileRepository;
import com.handmadeqr.repository.QrScanLogRepository;
import com.handmadeqr.repository.QrCodeRepository;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QrCodeService {

    private final QrCodeRepository qrCodeRepository;
    private final QrDownloadLogRepository qrDownloadLogRepository;
    private final QrFileRepository qrFileRepository;
    private final QrScanLogRepository qrScanLogRepository;
    private final Path uploadDir;

    public QrCodeService(
            QrCodeRepository qrCodeRepository,
            QrDownloadLogRepository qrDownloadLogRepository,
            QrFileRepository qrFileRepository,
            QrScanLogRepository qrScanLogRepository,
            @Value("${file.upload-dir}") String uploadDir
    ) {
        this.qrCodeRepository = qrCodeRepository;
        this.qrDownloadLogRepository = qrDownloadLogRepository;
        this.qrFileRepository = qrFileRepository;
        this.qrScanLogRepository = qrScanLogRepository;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public QrCodeResponse createQrCode(User user, QrCodeCreateRequest request) {
        validateQrContent(request.qrType(), request.content());

        QrCode qrCode = new QrCode(
                user,
                request.title(),
                request.qrType(),
                request.content(),
                request.description(),
                request.isPublic(),
                createPublicKey()
        );

        return QrCodeResponse.from(qrCodeRepository.save(qrCode));
    }

    @Transactional(readOnly = true)
    public QrPreviewResponse previewQrCode(QrCodeCreateRequest request) {
        validateQrContent(request.qrType(), request.content());

        return QrPreviewResponse.valid(
                request.title(),
                request.qrType(),
                resolvePreviewTarget(request.qrType(), request.content()),
                request.content(),
                request.isPublic()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<QrCodeResponse> getMyQrCodes(User user, int page, int size) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return PageResponse.from(qrCodeRepository
                .findByUserAndStatus(user, QrCodeStatus.ACTIVE, pageRequest)
                .map(QrCodeResponse::from));
    }

    @Transactional(readOnly = true)
    public QrCodeResponse getMyQrCode(User user, Long qrCodeId) {
        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        return QrCodeResponse.from(qrCode);
    }

    @Transactional
    public QrCodeResponse updateMyQrCode(User user, Long qrCodeId, QrCodeUpdateRequest request) {
        validateQrContent(request.qrType(), request.content());

        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        qrCode.update(
                request.title(),
                request.qrType(),
                request.content(),
                request.description(),
                request.isPublic()
        );

        return QrCodeResponse.from(qrCode);
    }

    @Transactional
    public void deleteMyQrCode(User user, Long qrCodeId) {
        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        qrCode.delete();
    }

    @Transactional
    public QrDownloadResponse recordDownload(User user, Long qrCodeId) {
        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        qrCode.increaseDownloadCount();
        qrDownloadLogRepository.save(new QrDownloadLog(qrCode, user));

        return new QrDownloadResponse(qrCode.getId(), qrCode.getDownloadCount());
    }

    @Transactional
    public QrImageDownload downloadQrImage(User user, Long qrCodeId, String publicBaseUrl) {
        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        qrCode.increaseDownloadCount();
        qrDownloadLogRepository.save(new QrDownloadLog(qrCode, user));

        String qrValue = resolveQrImageValue(qrCode, publicBaseUrl);
        return new QrImageDownload(generateQrPng(qrValue), "qr-code-" + qrCode.getId() + ".png");
    }

    @Transactional
    public QrFileResponse uploadFile(User user, Long qrCodeId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required.");
        }

        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        try {
            Files.createDirectories(uploadDir);

            String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null
                    ? "upload"
                    : file.getOriginalFilename());
            String storedName = createStoredName(originalName);
            Path targetPath = uploadDir.resolve(storedName).normalize();

            if (!targetPath.startsWith(uploadDir)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file path.");
            }

            file.transferTo(targetPath);

            QrFile savedFile = qrFileRepository.save(new QrFile(
                    qrCode,
                    originalName,
                    storedName,
                    targetPath.toString(),
                    resolveFileType(file),
                    file.getSize()
            ));

            return QrFileResponse.from(savedFile);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload file.");
        }
    }

    @Transactional(readOnly = true)
    public List<QrFileResponse> getMyQrFiles(User user, Long qrCodeId) {
        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        return qrFileRepository.findByQrCodeOrderByCreatedAtDesc(qrCode)
                .stream()
                .map(QrFileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<QrScanLogResponse> getMyQrScanLogs(User user, Long qrCodeId, int page, int size) {
        QrCode qrCode = qrCodeRepository.findByIdAndUserAndStatus(qrCodeId, user, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR code not found."));

        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "scannedAt")
        );

        return PageResponse.from(qrScanLogRepository.findByQrCode(qrCode, pageRequest)
                .map(QrScanLogResponse::from));
    }

    private String createPublicKey() {
        String publicKey;
        do {
            publicKey = UUID.randomUUID().toString().replace("-", "");
        } while (qrCodeRepository.existsByPublicKey(publicKey));
        return publicKey;
    }

    private String createStoredName(String originalName) {
        String extension = "";
        int extensionIndex = originalName.lastIndexOf('.');
        if (extensionIndex >= 0) {
            extension = originalName.substring(extensionIndex);
        }

        String storedName;
        do {
            storedName = UUID.randomUUID() + extension;
        } while (qrFileRepository.existsByStoredName(storedName));
        return storedName;
    }

    private String resolveFileType(MultipartFile file) {
        if (file.getContentType() == null || file.getContentType().isBlank()) {
            return "application/octet-stream";
        }
        return file.getContentType();
    }

    private void validateQrContent(com.handmadeqr.entity.QrType qrType, String content) {
        if (qrType == com.handmadeqr.entity.QrType.URL && !isValidHttpUrl(content)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "URL QR content must be a valid http or https URL.");
        }

        if (qrType == com.handmadeqr.entity.QrType.EMAIL && !isValidEmail(content)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Email QR content must be a valid email address.");
        }
    }

    private String resolvePreviewTarget(com.handmadeqr.entity.QrType qrType, String content) {
        return switch (qrType) {
            case URL -> content;
            case EMAIL -> "mailto:" + content;
            default -> null;
        };
    }

    private boolean isValidHttpUrl(String content) {
        try {
            URI uri = new URI(content);
            return uri.getScheme() != null
                    && (uri.getScheme().equalsIgnoreCase("http") || uri.getScheme().equalsIgnoreCase("https"))
                    && uri.getHost() != null;
        } catch (URISyntaxException exception) {
            return false;
        }
    }

    private boolean isValidEmail(String content) {
        return content != null && content.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private String resolveQrImageValue(QrCode qrCode, String publicBaseUrl) {
        if (qrCode.isPublicQr()) {
            return publicBaseUrl + "/public/qr-codes/" + qrCode.getPublicKey() + "/resolve";
        }
        return qrCode.getContent();
    }

    private byte[] generateQrPng(String value) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(
                    qrCodeWriter.encode(value, BarcodeFormat.QR_CODE, 512, 512),
                    "PNG",
                    outputStream
            );
            return outputStream.toByteArray();
        } catch (WriterException | IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate QR image.");
        }
    }
}
