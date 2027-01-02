package roomescape.auth;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import roomescape.member.MemberResponse;

@RestController
public class LoginController {
    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@RequestBody LoginRequest request) {
        String token = loginService.login(request);
        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true).path("/").sameSite("Lax").build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }

    @GetMapping("/login/check")
    public MemberResponse check(@CookieValue(name = "token", required = false) String token) {
        if (token == null) {
            throw new AuthenticationException();
        }
        LoginMember member = loginService.findLoginMember(token);
        return new MemberResponse(member.id(), member.name(), member.email());
    }
}
