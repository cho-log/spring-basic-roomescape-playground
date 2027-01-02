# Spring 방탈출 인증

## 코드 구조
```
java
└── roomescape
    ├── RoomescapeApplication.java                # 애플리케이션 실행 진입점
    ├── PageController.java                       # 화면 응답
    ├── ExceptionController.java                  # 전역 예외 처리
    ├── member
    │   ├── MemberController.java                 # 회원 가입, 로그인, 로그인 확인, 로그아웃 API
    │   ├── MemberService.java                    # 회원 비즈니스 로직
    │   ├── MemberDao.java                        # 회원 데이터 DB 접근
    │   ├── Member.java                           # 회원 도메인 객체
    │   ├── MemberRequest.java                    # 회원 가입 요청 DTO
    │   ├── MemberResponse.java                   # 회원 가입 응답 DTO
    │   ├── LoginRequest.java                     # 로그인 요청 DTO
    │   ├── LoginCheckResponse.java               # 로그인 확인 응답 DTO
    │   ├── LoginMember.java                      # 로그인한 회원 정보
    │   ├── LoginMemberArgumentResolver.java      # 쿠키의 토큰으로 LoginMember 생성
    │   ├── JwtTokenProvider.java                 # JWT 생성, 회원 id 조회
    │   └── WebConfig.java                        # ArgumentResolver 등록
    ├── reservation
    │   ├── ReservationController.java            # 예약 조회/생성/삭제 API
    │   ├── ReservationService.java               # 예약 비즈니스 로직
    │   ├── ReservationDao.java                   # 예약 데이터 DB 접근
    │   ├── Reservation.java                      # 예약 도메인 객체
    │   ├── ReservationRequest.java               # 예약 생성 요청 DTO
    │   └── ReservationResponse.java              # 예약 응답 DTO
    ├── theme
    │   ├── ThemeController.java                  # 테마 API
    │   ├── ThemeDao.java                         # 테마 데이터 DB 접근
    │   └── Theme.java                            # 테마 도메인 객체
    └── time
        ├── TimeController.java                   # 시간 API
        ├── TimeService.java                      # 시간 비즈니스 로직
        ├── TimeDao.java                          # 시간 데이터 DB 접근
        ├── Time.java                             # 시간 도메인 객체
        └── AvailableTime.java                    # 예약 가능 시간 정보
```

## 1단계 - 로그인
- 이메일과 비밀번호로 회원을 조회해 JWT 토큰 생성
- 토큰을 `token` 쿠키(`HttpOnly`, `Path=/`)에 담아 응답
  - Request
    ```
    POST /login HTTP/1.1
    content-type: application/json

    {
      "email": "admin@email.com",
      "password": "password"
    }
    ```
  - Response
    ```
    HTTP/1.1 200
    Set-Cookie: token={JWT}; Path=/; HttpOnly
    ```
- 쿠키의 토큰으로 로그인한 회원 정보 조회
  - Request
    ```
    GET /login/check HTTP/1.1
    cookie: token={JWT}
    ```
  - Response
    ```
    HTTP/1.1 200
    Content-Type: application/json

    {
      "name": "어드민"
    }
    ```

## 2단계 - 로그인 리팩터링
- `HandlerMethodArgumentResolver`로 쿠키의 토큰에서 `LoginMember`를 만드는 로직 분리
- 예약 생성 시 예약자 결정
  - `name`이 있으면 해당 이름의 회원으로 예약
  - `name`이 없으면 로그인한 회원으로 예약
  - Request
    ```
    POST /reservations HTTP/1.1
    content-type: application/json
    cookie: token={JWT}

    {
      "date": "2024-03-01",
      "theme": "1",
      "time": "1"
    }
    ```
  - Response
    ```
    HTTP/1.1 201
    Location: /reservations/{id}
    Content-Type: application/json

    {
      "id": 4,
      "name": "어드민",
      "theme": "테마1",
      "date": "2024-03-01",
      "time": "10:00"
    }
    ```
