package roomescape.member;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Cookie;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class MemberControllerTest {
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
}
