# 01. ERD 설계

자세한 ERD 자료는 `docs/erd` 폴더를 확인합니다.

백엔드 개발에서 ERD는 Entity 설계의 기준이 됩니다.

## 핵심 테이블

| 테이블 | 설명 |
|---|---|
| users | 회원 정보 |
| qr_codes | QR 코드 정보 |
| files | QR 이미지 및 첨부파일 |
| refresh_tokens | JWT Refresh Token |
| audit_logs | 관리자 작업 로그 |
| qr_scan_logs | QR 스캔 로그 |
| qr_download_logs | QR 다운로드 로그 |

