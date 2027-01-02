# Spring MVC (인증)

## 1단계 - 로그인
- 로그인 요청에 응답하는 API 구현
  - `POST /login`: 로그인 성공 시 `200 OK` 반환
  - 요청 Body의 email, password를 이용해 멤버 조회
  - 조회한 멤버 정보로 JWT 생성
    - sub: 회원 ID
    - name, email, role: 로그인 사용자 정보
    - 토큰 유효기간: 15분
  - Cookie에 토큰 추가 및 응답
    - Cookie 이름: token
    - HttpOnly: true
    - Path: /
  - 예외처리
    - 이메일이 누락되거나 잘못된 형식인 경우 `400 Bad Request` 반환
    - 비밀번호가 누락된 경우 `400 Bad Request` 반환
    - 이메일 또는 비밀번호 불일치 시 `401 Unauthorized` 반환

- 인증 정보 조회 API 구현
  - `GET /login/check`: 인증 정보 성공 시 `200 OK` 반환
  - 요청 Cookie에서 token 추출
  - JWT 서명, 만료 및 필수 회원 정보 검증
  - DB 조회 없이 토큰의 회원 정보로 로그인 사용자 확인
  - 응답 Body에 멤버 이름(`name`) 반환
  - 예외처리
    - 토큰이 누락된 경우 `401 Unauthorized` 반환
    - 유효하지 않은 토큰일 경우 `401 Unauthorized` 반환
    - 토큰의 유효기간이 만료된 경우 `401 Unauthorized` 반환
    - 토큰의 회원 ID가 누락되거나 숫자가 아닌 경우 `401 Unauthorized` 반환
    - 토큰의 name, email, role이 누락되거나 빈 문자열·공백 또는 문자열이 아닌 경우 `401 Unauthorized` 반환


## 2단계 - 로그인 리팩토링
- 로그인 사용자 정보 조회 로직 분리
  - `HandlerMethodArgumentResolver`를 이용해 Cookie의 인증 정보를 멤버 객체로 변환
  - 요청 Cookie에서 token 추출 및 JWT 유효성 검증
  - 검증된 토큰의 id(sub), name, email, role로 DB 조회 없이 `LoginMember` 객체 생성
  - 컨트롤러 메서드에서 `LoginMember` 객체를 주입받도록 ArgumentResolver 등록
  - 로그인 사용자 정보는 토큰 발급 시점의 값을 사용하며, 인증 시 DB의 회원 존재 여부를 다시 확인하지 않음

- 예약 생성 기능 변경
  - `POST /reservations`: 예약 생성 성공 시 `201 Created` 반환
  - `ReservationRequest`의 name 유무에 따라 예약할 멤버 조회
    - name 값이 있으면 해당 이름으로 멤버 조회 (기존 관리자 예약 생성 기능)
    - name 값이 없거나 빈 문자열·공백이면 Cookie의 인증 정보로 생성한 로그인 멤버 사용
    - name 값과 로그인 정보가 모두 있으면 name 값 우선 적용
  - 컨트롤러에서 주입받은 `LoginMember`를 예약 생성에 활용
  - 응답 Body의 name에 실제 예약한 멤버의 이름 반환

## 패키지 구조

```text
src
├── main
│   ├── java
│   │   └── roomescape
│   │       ├── auth
│   │       │   ├── AuthController.java               # 로그인 및 인증 정보 조회 API
│   │       │   ├── AuthService.java                  # 로그인 처리 및 토큰 기반 로그인 사용자 정보 반환
│   │       │   ├── JwtTokenProvider.java             # JWT 생성, 검증 및 LoginMember 생성
│   │       │   ├── LoginCheckResponse.java           # 인증 정보 조회 응답 데이터
│   │       │   ├── LoginFailedException.java         # 로그인 실패 예외
│   │       │   ├── LoginMember.java                  # 로그인 사용자 정보
│   │       │   ├── LoginMemberArgumentResolver.java  # Cookie 인증 정보를 LoginMember로 변환하여 주입
│   │       │   ├── LoginRequest.java                 # 로그인 요청 데이터 및 입력값 검증
│   │       │   └── UnauthorizedException.java        # 인증 실패 예외
│   │       ├── config
│   │       │   └── WebMvcConfig.java                 # 로그인 사용자 ArgumentResolver 등록
│   │       ├── member
│   │       │   ├── Member.java
│   │       │   ├── MemberController.java
│   │       │   ├── MemberDao.java                    # 로그인 및 요청 이름에 해당하는 회원 조회
│   │       │   ├── MemberRequest.java
│   │       │   ├── MemberResponse.java
│   │       │   └── MemberService.java
│   │       ├── reservation
│   │       │   ├── Reservation.java
│   │       │   ├── ReservationController.java        # 로그인 사용자 정보를 주입받아 예약 생성
│   │       │   ├── ReservationDao.java               # 서비스에서 결정한 예약자 이름 저장
│   │       │   ├── ReservationRequest.java
│   │       │   ├── ReservationResponse.java
│   │       │   └── ReservationService.java           # 요청 이름 또는 로그인 정보로 예약자 결정
│   │       ├── theme/
│   │       ├── time/
│   │       ├── ExceptionController.java              # 예외별 HTTP 응답 처리
│   │       ├── PageController.java
│   │       └── RoomescapeApplication.java
│   └── resources
│       ├── static/
│       ├── templates/
│       ├── application.properties                    # JWT 서명 키 설정
│       ├── logback-access.xml
│       └── schema.sql
└── test
    └── java
        └── roomescape
            ├── auth
            │   ├── AuthControllerTest.java           # 로그인 및 인증 정보 조회 테스트
            │   └── AuthServiceTest.java              # DB 조회 없는 토큰 기반 LoginMember 생성 테스트
            ├── reservation
            │   └── ReservationControllerTest.java    # 예약 생성의 이름 입력 및 인증 경계 조건 테스트
            └── MissionStepTest.java                  # 1,2단계 요구사항 테스트
```
