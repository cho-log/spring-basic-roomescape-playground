package roomescape.reservation;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ReservationControllerTest {
    @Test
    void 존재하지_않는_이름으로_예약하면_실패한다() {
        String token = createToken("admin@email.com", "password");
        Map<String, String> params = Map.of(
                "name", "존재하지 않는 회원",
                "date", "2024-03-01",
                "time", "1",
                "theme", "1"
        );

        RestAssured.given().log().all()
                   .contentType(ContentType.JSON)
                   .cookie("token", token)
                   .body(params)
                   .when().post("/reservations")
                   .then().log().all()
                   .statusCode(400)
                   .body("message", equalTo("해당 이름의 회원이 존재하지 않습니다."));
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {"   "})
    void 이름이_빈_문자열이거나_공백이면_로그인_사용자로_예약한다(String name) {
        String token = createToken("admin@email.com", "password");
        Map<String, String> params = Map.of(
                "name", name,
                "date", "2024-03-01",
                "time", "1",
                "theme", "1"
        );

        RestAssured.given().log().all()
                   .contentType(ContentType.JSON)
                   .cookie("token", token)
                   .body(params)
                   .when().post("/reservations")
                   .then().log().all()
                   .statusCode(201)
                   .body("name", equalTo("어드민"));
    }

    @Test
    void 로그인_쿠키가_없으면_예약에_실패한다() {
        Map<String, String> params = Map.of(
                "date", "2024-03-01",
                "time", "1",
                "theme", "1"
        );

        RestAssured.given().log().all()
                   .contentType(ContentType.JSON)
                   .body(params)
                   .when().post("/reservations")
                   .then().log().all()
                   .statusCode(401)
                   .body("message", equalTo("토큰이 존재하지 않습니다."));
    }

    private String createToken(String email, String password) {
        Map<String, String> params = Map.of(
                "email", email,
                "password", password
        );

        String token = RestAssured.given().log().all()
                                 .contentType(ContentType.JSON)
                                 .body(params)
                                 .when().post("/login")
                                 .then().log().all()
                                 .statusCode(200)
                                 .extract().cookie("token");

        assertThat(token).isNotBlank();
        return token;
    }
}
