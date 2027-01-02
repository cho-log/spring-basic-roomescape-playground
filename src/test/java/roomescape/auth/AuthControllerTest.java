package roomescape.auth;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Cookie;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class AuthControllerTest {
    @Value("${roomescape.auth.jwt.secret}")
    private String secretKey;

    @Test
    void 올바른_이메일과_비밀번호로_로그인에_성공한다() {
        Map<String, String> params = Map.of(
                "email", "admin@email.com",
                "password", "password"
        );

        Response response = requestLogin(params)
                .statusCode(200)
                .extract().response();

        Cookie cookie = response.getDetailedCookie("token");

        assertThat(cookie).isNotNull();
        assertThat(cookie.getValue()).isNotBlank();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/");
    }

    @Test
    void 이메일이_누락되면_로그인에_실패한다() {
        Map<String, String> params = Map.of(
                "password", "password"
        );

        assertLoginFailure(
                params, 400,
                equalTo("이메일은 필수입니다.")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 이메일이_null이거나_빈_문자열이면_로그인에_실패한다(String email) {
        Map<String, String> params = new HashMap<>();
        params.put("email", email);
        params.put("password", "password");

        assertLoginFailure(
                params, 400,
                equalTo("이메일은 필수입니다.")
        );
    }

    @Test
    void 이메일이_공백이면_로그인에_실패한다() {
        Map<String, String> params = Map.of(
                "email", "   ",
                "password", "password"
        );

        assertLoginFailure(params, 400, anyOf(
                equalTo("이메일은 필수입니다."),
                equalTo("올바른 이메일 형식이 아닙니다.")
        ));
    }

    @Test
    void 이메일_형식이_잘못되면_로그인에_실패한다() {
        Map<String, String> params = Map.of(
                "email", "email",
                "password", "password"
        );

        assertLoginFailure(
                params, 400,
                equalTo("올바른 이메일 형식이 아닙니다.")
        );
    }

    @Test
    void 비밀번호가_누락되면_로그인에_실패한다() {
        Map<String, String> params = Map.of(
                "email", "admin@email.com"
        );

        assertLoginFailure(
                params, 400,
                equalTo("비밀번호는 필수입니다.")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 비밀번호가_비어있으면_로그인에_실패한다(String password) {
        Map<String, String> params = new HashMap<>();
        params.put("email", "admin@email.com");
        params.put("password", password);

        assertLoginFailure(
                params, 400,
                equalTo("비밀번호는 필수입니다.")
        );
    }

    @Test
    void 존재하지_않는_이메일로_로그인에_실패한다() {
        Map<String, String> params = Map.of(
                "email", "test@email.com",
                "password", "password"
        );

        assertLoginFailure(
                params, 401,
                equalTo("이메일 또는 비밀번호가 일치하지 않습니다.")
        );
    }

    @Test
    void 비밀번호가_일치하지_않으면_로그인에_실패한다() {
        Map<String, String> params = Map.of(
                "email", "admin@email.com",
                "password", "test-password"
        );

        assertLoginFailure(
                params, 401,
                equalTo("이메일 또는 비밀번호가 일치하지 않습니다.")
        );
    }

    private ValidatableResponse requestLogin(Map<String, String> params) {
        return RestAssured.given()
                          .contentType(ContentType.JSON)
                          .body(params)
                          .when().post("/login")
                          .then();
    }

    private void assertLoginFailure(
            Map<String, String> params,
            int statusCode,
            Matcher<String> message
    ) {
        Response response = requestLogin(params)
                .statusCode(statusCode)
                .body("message", message)
                .extract().response();

        assertThat(response.getCookie("token")).isNull();
    }

    @Test
    void 인증_정보_조회에_성공한다() {
        Map<String, String> params = Map.of(
                "email", "admin@email.com",
                "password", "password"
        );

        Response response = requestLogin(params)
                .statusCode(200)
                .extract().response();

        String token = response.getCookie("token");

        requestLoginCheck(token)
                .statusCode(200)
                .body("name", equalTo("어드민"));
    }

    @Test
    void 토큰이_누락되면_인증에_실패한다() {
        assertLoginCheckFailure(
                null,
                equalTo("토큰이 존재하지 않습니다.")
        );
    }

    @Test
    void 토큰이_비어_있으면_인증에_실패한다() {
        assertLoginCheckFailure(
                "",
                equalTo("토큰이 존재하지 않습니다.")
        );
    }

    @Test
    void 토큰의_형식이_올바르지_않으면_인증에_실패한다() {
        assertLoginCheckFailure(
                "invalid-token",
                equalTo("유효하지 않은 토큰입니다.")
        );
    }

    @Test
    void 토큰의_서명이_일치하지_않으면_인증에_실패한다() {
        SecretKey invalidKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);

        Date now = new Date();
        long expiration = 1000 * 60 * 15;

        String token = createToken(
                "1",
                new Date(now.getTime() + expiration),
                invalidKey
        );

        assertLoginCheckFailure(
                token,
                equalTo("유효하지 않은 토큰입니다.")
        );
    }

    @Test
    void 토큰이_만료되면_인증에_실패한다() {
        Date now = new Date();

        String token = createToken(
                "1",
                new Date(now.getTime() - 60_000),
                signingKey()
        );

        assertLoginCheckFailure(
                token,
                equalTo("만료된 토큰입니다.")
        );
    }

    @Test
    void 토큰의_멤버_ID가_누락되면_인증에_실패한다() {
        Date now = new Date();
        long expiration = 1000 * 60 * 15;

        String token = createToken(
                null,
                new Date(now.getTime() + expiration),
                signingKey()
        );

        assertLoginCheckFailure(
                token,
                equalTo("유효하지 않은 토큰입니다.")
        );
    }

    @Test
    void 토큰의_멤버_ID가_숫자가_아니면_인증에_실패한다() {
        Date now = new Date();
        long expiration = 1000 * 60 * 15;

        String token = createToken(
                "abc",
                new Date(now.getTime() + expiration),
                signingKey()
        );

        assertLoginCheckFailure(
                token,
                equalTo("유효하지 않은 토큰입니다.")
        );
    }

    @Test
    void DB에_회원이_없어도_유효한_토큰의_정보로_인증한다() {
        Date now = new Date();
        long expiration = 1000 * 60 * 15;

        String token = createToken(
                String.valueOf(Long.MAX_VALUE),
                new Date(now.getTime() + expiration),
                signingKey(),
                Map.of(
                        "name", "토큰회원",
                        "email", "token@email.com",
                        "role", "USER"
                )
        );

        requestLoginCheck(token)
                .statusCode(200)
                .body("name", equalTo("토큰회원"));
    }

    @ParameterizedTest
    @MethodSource("invalidMemberClaims")
    void 토큰의_회원_정보가_누락되거나_유효하지_않으면_인증에_실패한다(
            String claimName,
            Object value
    ) {
        Map<String, Object> claims = new HashMap<>(Map.of(
                "name", "어드민",
                "email", "admin@email.com",
                "role", "ADMIN"
        ));
        claims.put(claimName, value);

        String token = createToken(
                "1",
                new Date(System.currentTimeMillis() + 60_000),
                signingKey(),
                claims
        );

        assertLoginCheckFailure(token, equalTo("유효하지 않은 토큰입니다."));
    }

    private static Stream<Arguments> invalidMemberClaims() {
        return Stream.of("name", "email", "role")
                .flatMap(claimName -> Stream.<Object>of(null, "", "   ", 123)
                        .map(value -> Arguments.of(claimName, value)));
    }

    private ValidatableResponse requestLoginCheck(String token) {
        RequestSpecification request = RestAssured.given();

        if (token != null) {
            request.header("Cookie", "token=" + token);
        }

        return request.when()
                      .get("/login/check")
                      .then();
    }

    private void assertLoginCheckFailure(
            String token,
            Matcher<String> message
    ) {
        requestLoginCheck(token)
                .statusCode(401)
                .body("message", message);
    }

    private String createToken(
            String subject,
            Date expiration,
            SecretKey signingKey
    ) {
        return createToken(subject, expiration, signingKey, Map.of(
                "name", "어드민",
                "email", "admin@email.com",
                "role", "ADMIN"
        ));
    }

    private String createToken(
            String subject,
            Date expiration,
            SecretKey signingKey,
            Map<String, Object> claims
    ) {
        Date now = new Date();

        JwtBuilder builder = Jwts.builder()
                                 .setClaims(claims)
                                 .setIssuedAt(now)
                                 .setExpiration(expiration);

        if (subject != null) {
            builder.setSubject(subject);
        }

        return builder.signWith(signingKey)
                      .compact();
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }
}
