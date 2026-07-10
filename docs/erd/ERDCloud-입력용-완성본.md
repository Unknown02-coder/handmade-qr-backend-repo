# Handmade QR ERDCloud 입력용 완성본

## 0. 설계 기준

Handmade QR은 사용자가 QR 코드를 생성하고 관리하는 서비스이며, 관리자는 회원, QR, 로그를 관리한다.

ERD는 실무 구조에 맞춰 다음 기준으로 설계한다.

- 회원과 QR은 `users`와 `qr_codes`로 분리한다.
- Entity를 API 응답으로 직접 노출하지 않는 구조를 전제로 한다.
- 삭제는 실제 삭제보다 상태값 변경을 우선한다.
- 관리자 작업은 반드시 `audit_logs`에 남긴다.
- QR 스캔/다운로드 통계는 로그 테이블로 분리한다.
- JWT Refresh Token은 DB에서 관리해 로그아웃과 토큰 만료 처리를 가능하게 한다.

## 1. 테이블 목록

| 번호 | 테이블명 | 설명 |
|---:|---|---|
| 1 | users | 회원 정보 |
| 2 | qr_codes | QR 코드 정보 |
| 3 | files | QR 이미지 및 첨부 파일 정보 |
| 4 | refresh_tokens | JWT Refresh Token 관리 |
| 5 | audit_logs | 관리자 작업 로그 |
| 6 | qr_scan_logs | QR 스캔 로그 |
| 7 | qr_download_logs | QR 다운로드 로그 |

## 2. users

회원 정보를 저장하는 테이블이다.

| 컬럼명 | 타입 | PK | FK | NN | UQ | INDEX | 기본값 | 설명 |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | Y |  | Y |  |  | AUTO_INCREMENT | 회원 고유 번호 |
| email | VARCHAR(100) |  |  | Y | Y | Y |  | 로그인 이메일 |
| password | VARCHAR(255) |  |  | Y |  |  |  | 암호화된 비밀번호 |
| nickname | VARCHAR(50) |  |  | Y |  |  |  | 닉네임 |
| role | VARCHAR(20) |  |  | Y |  | Y | USER | 권한, USER 또는 ADMIN |
| status | VARCHAR(20) |  |  | Y |  | Y | ACTIVE | 계정 상태 |
| last_login_at | DATETIME |  |  |  |  |  | NULL | 마지막 로그인 시간 |
| created_at | DATETIME |  |  | Y |  |  | CURRENT_TIMESTAMP | 생성일 |
| updated_at | DATETIME |  |  | Y |  |  | CURRENT_TIMESTAMP | 수정일 |

권장 상태값:

| 컬럼 | 값 |
|---|---|
| role | USER, ADMIN |
| status | ACTIVE, BLOCKED, DELETED |

인덱스:

| 이름 | 컬럼 | 목적 |
|---|---|---|
| uq_users_email | email | 이메일 중복 가입 방지 |
| idx_users_role | role | 관리자/사용자 조회 |
| idx_users_status | status | 활성/정지 회원 필터 |

## 3. qr_codes

사용자가 생성한 QR 코드의 핵심 정보를 저장하는 테이블이다.

| 컬럼명 | 타입 | PK | FK | NN | UQ | INDEX | 기본값 | 설명 |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | Y |  | Y |  |  | AUTO_INCREMENT | QR 고유 번호 |
| user_id | BIGINT |  | users.id | Y |  | Y |  | QR 생성자 |
| title | VARCHAR(100) |  |  | Y |  | Y |  | QR 제목 |
| qr_type | VARCHAR(30) |  |  | Y |  | Y |  | QR 타입 |
| content | TEXT |  |  | Y |  |  |  | QR에 담을 실제 데이터 |
| description | VARCHAR(500) |  |  |  |  |  | NULL | QR 설명 |
| is_public | BOOLEAN |  |  | Y |  | Y | false | 공개 여부 |
| public_key | VARCHAR(80) |  |  | Y | Y | Y |  | 외부 접근용 고유 키 |
| status | VARCHAR(20) |  |  | Y |  | Y | ACTIVE | QR 상태 |
| scan_count | INT |  |  | Y |  |  | 0 | 누적 스캔 수 |
| download_count | INT |  |  | Y |  |  | 0 | 누적 다운로드 수 |
| created_at | DATETIME |  |  | Y |  | Y | CURRENT_TIMESTAMP | 생성일 |
| updated_at | DATETIME |  |  | Y |  |  | CURRENT_TIMESTAMP | 수정일 |

권장 타입값:

| 컬럼 | 값 |
|---|---|
| qr_type | URL, TEXT, EMAIL, CONTACT, WIFI, FILE_IMAGE |
| status | ACTIVE, DELETED |

인덱스:

| 이름 | 컬럼 | 목적 |
|---|---|---|
| idx_qr_codes_user_id | user_id | 내 QR 목록 조회 |
| idx_qr_codes_type | qr_type | QR 타입 필터 |
| idx_qr_codes_status | status | 삭제 제외 조회 |
| idx_qr_codes_public | is_public | 공개 QR 조회 |
| uq_qr_codes_public_key | public_key | 공개 접근 키 중복 방지 |
| idx_qr_codes_created_at | created_at | 최신순 정렬 |

## 4. files

QR 이미지 파일과 사용자가 업로드한 첨부 파일을 저장하는 테이블이다.

| 컬럼명 | 타입 | PK | FK | NN | UQ | INDEX | 기본값 | 설명 |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | Y |  | Y |  |  | AUTO_INCREMENT | 파일 고유 번호 |
| qr_code_id | BIGINT |  | qr_codes.id | Y |  | Y |  | 연결된 QR |
| original_name | VARCHAR(255) |  |  | Y |  |  |  | 원본 파일명 |
| stored_name | VARCHAR(255) |  |  | Y | Y |  |  | 서버 저장 파일명 |
| file_path | VARCHAR(500) |  |  | Y |  |  |  | 저장 경로 |
| file_type | VARCHAR(50) |  |  | Y |  | Y |  | 파일 종류 |
| file_size | BIGINT |  |  | Y |  |  |  | 파일 크기 |
| created_at | DATETIME |  |  | Y |  |  | CURRENT_TIMESTAMP | 업로드일 |

권장 타입값:

| 컬럼 | 값 |
|---|---|
| file_type | QR_IMAGE, UPLOAD_IMAGE, UPLOAD_FILE |

인덱스:

| 이름 | 컬럼 | 목적 |
|---|---|---|
| idx_files_qr_code_id | qr_code_id | QR 상세에서 파일 조회 |
| uq_files_stored_name | stored_name | 저장 파일명 중복 방지 |
| idx_files_file_type | file_type | QR 이미지/첨부파일 구분 |

## 5. refresh_tokens

JWT Refresh Token을 저장하는 테이블이다.

| 컬럼명 | 타입 | PK | FK | NN | UQ | INDEX | 기본값 | 설명 |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | Y |  | Y |  |  | AUTO_INCREMENT | 토큰 고유 번호 |
| user_id | BIGINT |  | users.id | Y |  | Y |  | 토큰 소유자 |
| token | VARCHAR(500) |  |  | Y | Y |  |  | Refresh Token |
| expired_at | DATETIME |  |  | Y |  | Y |  | 만료 시간 |
| created_at | DATETIME |  |  | Y |  |  | CURRENT_TIMESTAMP | 생성일 |

인덱스:

| 이름 | 컬럼 | 목적 |
|---|---|---|
| idx_refresh_tokens_user_id | user_id | 사용자별 토큰 조회 |
| uq_refresh_tokens_token | token | 토큰 중복 방지 |
| idx_refresh_tokens_expired_at | expired_at | 만료 토큰 정리 |

## 6. audit_logs

관리자 작업 이력을 저장하는 테이블이다.

| 컬럼명 | 타입 | PK | FK | NN | UQ | INDEX | 기본값 | 설명 |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | Y |  | Y |  |  | AUTO_INCREMENT | 로그 고유 번호 |
| admin_user_id | BIGINT |  | users.id | Y |  | Y |  | 작업한 관리자 |
| action | VARCHAR(50) |  |  | Y |  | Y |  | 작업 종류 |
| target_type | VARCHAR(30) |  |  | Y |  | Y |  | 작업 대상 종류 |
| target_id | BIGINT |  |  | Y |  | Y |  | 작업 대상 ID |
| description | VARCHAR(500) |  |  |  |  |  | NULL | 작업 설명 |
| created_at | DATETIME |  |  | Y |  | Y | CURRENT_TIMESTAMP | 작업 시간 |

권장 값:

| 컬럼 | 값 |
|---|---|
| action | USER_BLOCK, USER_ACTIVE, QR_DELETE, LOGIN, LOGOUT |
| target_type | USER, QR_CODE, SYSTEM |

인덱스:

| 이름 | 컬럼 | 목적 |
|---|---|---|
| idx_audit_logs_admin_user_id | admin_user_id | 관리자별 작업 조회 |
| idx_audit_logs_action | action | 작업 종류별 필터 |
| idx_audit_logs_target | target_type, target_id | 특정 대상의 작업 이력 조회 |
| idx_audit_logs_created_at | created_at | 최신 로그 조회 |

## 7. qr_scan_logs

QR 코드가 스캔된 이력을 저장하는 테이블이다.

| 컬럼명 | 타입 | PK | FK | NN | UQ | INDEX | 기본값 | 설명 |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | Y |  | Y |  |  | AUTO_INCREMENT | 스캔 로그 고유 번호 |
| qr_code_id | BIGINT |  | qr_codes.id | Y |  | Y |  | 스캔된 QR |
| ip_address | VARCHAR(45) |  |  |  |  |  | NULL | 스캔 요청 IP |
| user_agent | VARCHAR(500) |  |  |  |  |  | NULL | 브라우저/기기 정보 |
| scanned_at | DATETIME |  |  | Y |  | Y | CURRENT_TIMESTAMP | 스캔 시간 |

인덱스:

| 이름 | 컬럼 | 목적 |
|---|---|---|
| idx_qr_scan_logs_qr_code_id | qr_code_id | QR별 스캔 통계 |
| idx_qr_scan_logs_scanned_at | scanned_at | 기간별 스캔 통계 |

## 8. qr_download_logs

QR 이미지가 다운로드된 이력을 저장하는 테이블이다.

| 컬럼명 | 타입 | PK | FK | NN | UQ | INDEX | 기본값 | 설명 |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | Y |  | Y |  |  | AUTO_INCREMENT | 다운로드 로그 고유 번호 |
| qr_code_id | BIGINT |  | qr_codes.id | Y |  | Y |  | 다운로드된 QR |
| user_id | BIGINT |  | users.id | Y |  | Y |  | 다운로드한 사용자 |
| downloaded_at | DATETIME |  |  | Y |  | Y | CURRENT_TIMESTAMP | 다운로드 시간 |

인덱스:

| 이름 | 컬럼 | 목적 |
|---|---|---|
| idx_qr_download_logs_qr_code_id | qr_code_id | QR별 다운로드 통계 |
| idx_qr_download_logs_user_id | user_id | 사용자별 다운로드 이력 |
| idx_qr_download_logs_downloaded_at | downloaded_at | 기간별 다운로드 통계 |

## 9. 관계 정리

| 부모 테이블 | 자식 테이블 | 관계 | FK | 설명 |
|---|---|---|---|---|
| users | qr_codes | 1:N | qr_codes.user_id | 한 회원은 여러 QR을 생성할 수 있다. |
| users | refresh_tokens | 1:N | refresh_tokens.user_id | 한 회원은 여러 기기에서 로그인할 수 있다. |
| users | audit_logs | 1:N | audit_logs.admin_user_id | 한 관리자는 여러 작업 로그를 남길 수 있다. |
| users | qr_download_logs | 1:N | qr_download_logs.user_id | 한 회원은 여러 QR을 다운로드할 수 있다. |
| qr_codes | files | 1:N | files.qr_code_id | 하나의 QR은 QR 이미지와 첨부파일을 가질 수 있다. |
| qr_codes | qr_scan_logs | 1:N | qr_scan_logs.qr_code_id | 하나의 QR은 여러 스캔 로그를 가진다. |
| qr_codes | qr_download_logs | 1:N | qr_download_logs.qr_code_id | 하나의 QR은 여러 다운로드 로그를 가진다. |

## 10. ERDCloud에서 그리는 순서

1. `users` 테이블을 먼저 만든다.
2. `qr_codes` 테이블을 만들고 `user_id`를 `users.id`에 연결한다.
3. `files`, `qr_scan_logs`, `qr_download_logs`를 `qr_codes.id`에 연결한다.
4. `refresh_tokens`를 `users.id`에 연결한다.
5. `audit_logs.admin_user_id`를 `users.id`에 연결한다.
6. `qr_download_logs.user_id`를 `users.id`에 연결한다.
7. `email`, `public_key`, `token`, `stored_name`은 UNIQUE로 체크한다.
8. 조회가 많은 컬럼은 INDEX로 표시한다.

## 11. 면접 답변용 핵심 설명

이 ERD는 단순 CRUD가 아니라 실제 운영을 고려해 설계했습니다.  
회원과 QR을 분리해 한 사용자가 여러 QR을 관리할 수 있도록 했고, QR 타입과 공개 여부, 상태값을 통해 다양한 QR 생성 기능을 지원합니다.  
파일은 QR과 분리해 QR 이미지와 첨부파일을 확장 가능하게 관리하고, Refresh Token 테이블을 두어 JWT 기반 인증에서 로그아웃과 토큰 만료 처리를 할 수 있게 했습니다.  
또한 관리자 작업은 audit_logs에 남겨 운영 추적이 가능하도록 했고, qr_scan_logs와 qr_download_logs를 통해 향후 통계 기능까지 확장할 수 있게 설계했습니다.
