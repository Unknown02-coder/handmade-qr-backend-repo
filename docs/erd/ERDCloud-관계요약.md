# Handmade QR ERDCloud 관계 요약

## 핵심 구조

```text
users
  ├─ qr_codes
  │    ├─ files
  │    ├─ qr_scan_logs
  │    └─ qr_download_logs
  ├─ refresh_tokens
  ├─ audit_logs
  └─ qr_download_logs
```

## 관계선 연결

| 연결 | 부모 | 자식 | 관계 |
|---|---|---|---|
| 1 | users.id | qr_codes.user_id | 1:N |
| 2 | users.id | refresh_tokens.user_id | 1:N |
| 3 | users.id | audit_logs.admin_user_id | 1:N |
| 4 | users.id | qr_download_logs.user_id | 1:N |
| 5 | qr_codes.id | files.qr_code_id | 1:N |
| 6 | qr_codes.id | qr_scan_logs.qr_code_id | 1:N |
| 7 | qr_codes.id | qr_download_logs.qr_code_id | 1:N |

## ERDCloud에서 표시할 주요 제약조건

| 테이블 | UNIQUE |
|---|---|
| users | email |
| qr_codes | public_key |
| files | stored_name |
| refresh_tokens | token |

## ERDCloud에서 INDEX 표시할 컬럼

| 테이블 | INDEX 컬럼 |
|---|---|
| users | role, status |
| qr_codes | user_id, qr_type, status, is_public, created_at |
| files | qr_code_id, file_type |
| refresh_tokens | user_id, expired_at |
| audit_logs | admin_user_id, action, target_type + target_id, created_at |
| qr_scan_logs | qr_code_id, scanned_at |
| qr_download_logs | qr_code_id, user_id, downloaded_at |

## ERDCloud 작성 팁

- `id`는 전부 PK로 설정한다.
- `*_id` 컬럼은 FK로 연결한다.
- `email`, `public_key`, `stored_name`, `token`은 UNIQUE로 설정한다.
- 날짜 컬럼은 `DATETIME`으로 통일한다.
- 상태값과 타입값은 ERDCloud에는 `VARCHAR`로 작성하고, 설명에 가능한 값을 적는다.
- 관계선은 전부 1:N으로 연결한다.
