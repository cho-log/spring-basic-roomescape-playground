# 방탈출 예약 관리

Spring MVC로 만든 방탈출 예약 애플리케이션입니다.
JWT를 쿠키에 담아 로그인을 처리하고, 로그인 정보를 활용해 예약을 생성합니다.

## 테스트 계정
| 역할 | 이메일 | 비밀번호 |
|---|---|---|
| 관리자 | admin@email.com | password |
| 사용자 | brown@email.com | password |


## 코드 구조

```
src
├── main
│   ├── java/roomescape
│   │   ├── RoomescapeApplication.java
│   │   ├── PageController.java                  # 화면 응답
│   │   ├── ExceptionController.java             # 예외를 400, 401로 응답
│   │   ├── auth                                 # 로그인, 인증
│   │   │   ├── LoginController.java             # 로그인, 인증 정보 조회 API
│   │   │   ├── LoginService.java                # 로그인 처리, 토큰으로 회원 조회
│   │   │   ├── JwtProvider.java                 # 토큰 생성, 검증
│   │   │   ├── CookieExtractor.java             # 쿠키에서 토큰 추출
│   │   │   ├── LoginMemberArgumentResolver.java # LoginMember 주입
│   │   │   ├── WebConfig.java                   # ArgumentResolver 등록
│   │   │   ├── LoginRequest.java                # 로그인 요청 DTO
│   │   │   ├── LoginMember.java                 # 로그인한 회원 정보
│   │   │   └── AuthorizationException.java      # 인증 실패 예외
│   │   ├── member                               # 회원가입, 로그아웃
│   │   ├── reservation                          # 예약
│   │   ├── theme                                # 테마
│   │   └── time                                 # 예약 시간
│   └── resources
│       ├── application.properties
│       ├── schema.sql                           # 테이블, 초기 데이터
│       ├── static                               # CSS, JavaScript
│       └── templates                            # HTML
└── test/java/roomescape
    └── MissionStepTest.java                     # 단계별 인수 테스트
```

## 인증 흐름

**로그인**

```
POST /login → LoginController → LoginService → MemberDao (회원 조회)
                                             → JwtProvider (토큰 생성)
            ← token 쿠키
```

**로그인이 필요한 요청**

```
token 쿠키 → LoginMemberArgumentResolver → CookieExtractor (토큰 추출)
                                         → LoginService (토큰 검증, 회원 조회)
           → 컨트롤러에 LoginMember 주입
```

## API

| Method | URI | 설명 | 로그인 |
|---|---|---|---|
| POST | `/login` | 로그인 | |
| GET | `/login/check` | 인증 정보 조회 | 필요 |
| POST | `/logout` | 로그아웃 | |
| POST | `/members` | 회원가입 | |
| GET | `/reservations` | 예약 목록 조회 | |
| POST | `/reservations` | 예약 생성 | 필요 |
| DELETE | `/reservations/{id}` | 예약 삭제 | |
| GET, POST | `/themes` | 테마 조회, 생성 | |
| DELETE | `/themes/{id}` | 테마 삭제 | |
| GET, POST | `/times` | 시간 조회, 생성 | |
| DELETE | `/times/{id}` | 시간 삭제 | |
| GET | `/available-times?date=&themeId=` | 예약 가능 시간 조회 | |
## 구현 기능

### 1단계: 로그인
**로그인 페이지**
- [x] `GET /login` 요청 시 `login.html` 페이지를 응답한다.

**로그인** (`POST /login`)
- [x] 요청 본문의 email과 password로 회원을 조회한다.
- [x] 조회한 회원의 id로 JWT를 생성한다.
- [x] 생성한 토큰을 `token` 쿠키에 담아 응답한다.

**인증 정보 조회** (`GET /login/check`)
- [x] 쿠키에서 토큰을 추출한다.
- [x] 토큰으로 회원을 찾아 회원 정보를 응답한다.

### 2단계: 로그인 리팩터링

- [x] `HandlerMethodArgumentResolver`로 `LoginMember`를 컨트롤러에 주입한다.
- [x] 예약 요청에 `name`이 있으면 해당 이름의 회원으로 예약한다.
- [x] `name`이 없으면 로그인한 회원으로 예약한다.

## 인증 흐름

```
로그인    POST /login → 회원 확인 → JWT 발급 → token 쿠키 저장
인증 요청  token 쿠키 → LoginMemberArgumentResolver → LoginMember → 컨트롤러
```

| 클래스 | 역할 |
|---|---|
| `JwtProvider` | 토큰 생성 및 검증 |
| `CookieExtractor` | 쿠키에서 토큰 추출 |
| `LoginService` | 로그인 처리, 토큰으로 회원 조회 |
| `LoginMemberArgumentResolver` | 컨트롤러에 `LoginMember` 주입 |
| `AuthorizationException` | 인증 실패 시 발생, `401`로 응답 |

