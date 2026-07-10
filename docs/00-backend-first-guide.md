# 00. 백엔드 처음 진행 가이드

이 문서는 Handmade QR 백엔드 레포를 처음 보는 사람을 위한 가이드입니다.

## 1. 이 레포가 담당하는 것

백엔드는 화면을 만드는 곳이 아닙니다.

백엔드는 프론트엔드가 요청한 데이터를 처리하고 DB와 연결하는 서버입니다.

```text
사용자
→ React 화면
→ Spring Boot API
→ MySQL DB
```

예를 들어 사용자가 QR 생성 버튼을 누르면 백엔드는 다음 일을 합니다.

```text
QR 생성 요청 받기
→ 로그인한 사용자 확인
→ 요청 데이터 검증
→ QR 데이터 생성
→ DB 저장
→ 응답 반환
```

## 2. 폴더 역할

| 폴더 | 역할 |
|---|---|
| controller | API 주소를 만들고 요청을 받는 곳 |
| service | 실제 기능 로직을 작성하는 곳 |
| repository | DB 조회/저장을 담당하는 곳 |
| entity | DB 테이블과 연결되는 클래스 |
| dto | 요청/응답 데이터 클래스 |
| security | 로그인, JWT, 권한 처리 |
| exception | 에러 처리 |
| config | Spring 설정 |

## 3. 개발 순서

백엔드 기능은 보통 아래 순서로 만듭니다.

```text
Entity
→ Repository
→ DTO
→ Service
→ Controller
→ Test
```

예를 들어 회원가입 기능은 이렇게 진행합니다.

```text
User Entity
→ UserRepository
→ SignupRequest / AuthResponse DTO
→ AuthService
→ AuthController
→ 회원가입 테스트
```

## 4. 중요한 규칙

- Entity를 API 응답으로 직접 반환하지 않습니다.
- Controller에는 비즈니스 로직을 많이 넣지 않습니다.
- Service에서 핵심 로직을 처리합니다.
- 비밀번호는 반드시 암호화해서 저장합니다.
- JWT secret은 코드에 직접 쓰지 않고 환경변수로 관리합니다.

## 5. 다음 백엔드 단계

현재 다음으로 해야 할 일은 API 설계입니다.

API 설계가 끝나면 아래 순서로 개발합니다.

1. 공통 응답 구조
2. 예외 처리 구조
3. User Entity
4. Auth API
5. JWT Security
6. QR Entity
7. QR CRUD API
8. 관리자 API

