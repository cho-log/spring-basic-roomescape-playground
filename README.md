# Spring MVC (인증)

## 1단계 - 로그인
- 로그인 요청에 응답하는 API 구현
  - `POST /login`: 로그인 성공 시 `200 OK` 반환
  - 요청 Body의 email, password를 이용해 멤버 조회
  - 조회한 멤버 정보로 JWT 생성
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
  - JWT 유효성 검증 및 멤버 ID 추출
  - 멤버 ID를 이용해 멤버 조회
  - 응답 Body에 멤버 이름(`name`) 반환
  - 예외처리
    - 토큰이 누락된 경우 `401 Unauthorized` 반환
    - 유효하지 않은 토큰일 경우 `401 Unauthorized` 반환
    - 토큰의 유효기간이 만료된 경우 `401 Unauthorized` 반환
    - 토큰에 해당하는 멤버가 없는 경우 `401 Unauthorized` 반환
