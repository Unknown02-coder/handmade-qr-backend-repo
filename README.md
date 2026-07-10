# Handmade QR Backend

Handmade QR 프로젝트의 Spring Boot 백엔드 서버입니다.

이 레포는 QR 생성 및 관리 서비스의 API, 인증, 권한, DB 연동, 관리자 기능을 담당합니다.

## 역할

```text
React Frontend
  ↓ HTTP API 요청
Spring Boot Backend
  ↓ JPA
MySQL
```

백엔드는 프론트엔드에서 요청한 데이터를 처리하고, MySQL에 저장된 회원과 QR 정보를 조회/수정합니다.

## 기술 스택

| 구분 | 기술 |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3 |
| Security | Spring Security, JWT |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL, H2 |
| Build | Gradle |
| CI/CD | Jenkins |

## 주요 기능

- 회원가입
- 로그인 / 로그아웃
- JWT Access Token / Refresh Token
- 내 정보 조회
- QR 생성 / 목록 / 상세 / 수정 / 삭제
- QR 다운로드
- 파일 업로드 관리
- 관리자 대시보드
- 회원 관리
- QR 관리
- 관리자 작업 로그
- QR 스캔 / 다운로드 로그

## 프로젝트 구조

```text
src/main/java/com/handmadeqr
├── config
├── controller
├── service
├── repository
├── entity
├── dto
├── security
├── exception
├── util
└── common
```

## 계층 역할

| 계층 | 역할 |
|---|---|
| Controller | HTTP 요청과 응답 처리 |
| Service | 비즈니스 로직 처리 |
| Repository | DB 접근 |
| Entity | DB 테이블 매핑 |
| DTO | API 요청/응답 데이터 |
| Security | 인증, 인가, JWT 처리 |

## 실행 방법

Java 17과 Gradle이 필요합니다.

```bash
gradle bootRun
```

로컬 실행 기본 주소:

```text
http://localhost:8080
```

## 환경 설정

로컬 개발은 H2 DB를 사용합니다.

운영 환경은 환경변수로 MySQL 접속 정보를 주입합니다.

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
```

## Jenkins CI

이 레포의 Jenkins 파이프라인은 백엔드 테스트를 실행합니다.

```text
Checkout
→ Backend Test
```

Docker와 AWS 배포 단계는 프로젝트 후반에 추가합니다.

## 관련 레포

프론트엔드 레포:

```text
handmade-qr-frontend
```

