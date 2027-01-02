package roomescape.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import roomescape.member.MemberResponse;

@RestController
@RequestMapping("/login")
public class LoginController {

    private final LoginService loginService;
    private final CookieExtractor cookieExtractor;

    public LoginController(LoginService loginService, CookieExtractor cookieExtractor) {
        this.loginService = loginService;
        this.cookieExtractor = cookieExtractor;
    }

    @PostMapping
    public ResponseEntity<Void> login(@RequestBody LoginRequest request
    , HttpServletResponse response){
        String token = loginService.login(request);

        Cookie cookie = new Cookie("token", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(3600);
        response.addCookie(cookie);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/check")
    public ResponseEntity<MemberResponse> checkLogin(HttpServletRequest request){
        String token = cookieExtractor.extractTokenFromCookie(request.getCookies());
        MemberResponse memberResponse = loginService.findMemberByToken(token);
        return ResponseEntity.ok(memberResponse);
    }


}
