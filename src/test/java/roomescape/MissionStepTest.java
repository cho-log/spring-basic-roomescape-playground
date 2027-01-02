package roomescape;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class MissionStepTest {

    @Test
    void 일단계() {
        Map<String, String> params = new HashMap<>();
        params.put("email", "admin@email.com");
        params.put("password", "password");

        ExtractableResponse<Response> response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(params)
                .when().post("/login")
                .then().log().all()
                .statusCode(200)
                .extract();

        String token = response.headers().get("Set-Cookie").getValue().split(";")[0].split("=")[1];

        assertThat(token).isNotBlank();

        RestAssured.given().cookie("token", token)
                .when().get("/login/check")
                .then().statusCode(200).body("name", org.hamcrest.Matchers.equalTo("어드민"));
    }

    @Test
    void 이단계() {
        String token = createToken("admin@email.com", "password");
        Map<String, String> params = new HashMap<>();
        params.put("date", "2024-03-01");
        params.put("time", "1");
        params.put("theme", "1");

        assertReservationName(params, token, "어드민");
        params.put("name", "브라운");
        assertReservationName(params, token, "브라운");
    }

    private void assertReservationName(Map<String, String> params, String token, String name) {
        RestAssured.given().body(params).cookie("token", token).contentType(ContentType.JSON)
                .when().post("/reservations")
                .then().statusCode(201).body("name", org.hamcrest.Matchers.equalTo(name));
    }

    private String createToken(String email, String password) {
        return RestAssured.given().contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
                .when().post("/login").then().statusCode(200).extract().cookie("token");
    }
}
