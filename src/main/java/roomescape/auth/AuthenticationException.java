package roomescape.auth;

public class AuthenticationException extends RuntimeException {
    public AuthenticationException() {
        super("로그인이 필요하거나 인증 정보가 올바르지 않습니다.");
    }
}
