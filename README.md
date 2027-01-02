# 방탈출 예약 관리 - 인증

## 기능 요구사항

### 1단계 - 로그인

#### 로그인
- `POST /login` 요청 body에 `email`, `password`를 담아 로그인한다.
- 로그인에 성공하면 응답 Cookie에 `token` 값으로 토큰을 담아 응답한다.
    - 토큰은 JWT 형식으로 만든다.
    - 토큰은 발급 후 1시간이 지나면 만료된다.
    - Cookie는 `HttpOnly`, `Path=/`로 설정한다.
- 이메일 또는 비밀번호가 일치하지 않으면 '401 Unauthorized'를 응답한다.

#### 인증 정보 조회
- `GET /login/check` 요청 시 Cookie의 토큰으로 로그인한 사용자의 이름을 응답한다.
- Cookie에 토큰이 없거나 토큰이 유효하지 않으면 '401 Unauthorized'를 응답한다.

```
GET /login/check

HTTP/1.1 200 OK
{
    "name": "어드민"
}
```

### 2단계 - 로그인 리팩터링

#### 로그인 리팩터링
- Cookie에 담긴 인증 정보로 회원 객체를 만드는 로직을 분리한다.
- `HandlerMethodArgumentResolver`를 활용해 로그인 회원 정보를 컨트롤러 메서드에 주입한다.

#### 예약 생성 기능 변경
- 관리자는 예약 요청에 `name`을 담아 해당 이름의 회원으로 예약할 수 있다.
- 예약 요청에 `name`이 없으면 로그인 정보로 회원을 찾아 예약한다.
- 관리자가 아닌 회원이 `name`을 담아 요청하면 '403 Forbidden'을 응답한다.
- 로그인하지 않고 예약하면 '401 Unauthorized'를 응답한다.
