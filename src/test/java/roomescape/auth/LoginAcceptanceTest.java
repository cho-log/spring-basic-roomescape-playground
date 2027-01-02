package roomescape.auth;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:login-test")
@AutoConfigureMockMvc
@Transactional
class LoginAcceptanceTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void issuesAnHttpOnlyCookieAndReturnsTheLoggedInMember() throws Exception {
        String token = login();
        mvc.perform(get("/login/check").cookie(new Cookie("token", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("name").value("어드민"))
                .andExpect(jsonPath("password").doesNotExist());
    }

    @Test
    void rejectsAnIncorrectPasswordWithoutIssuingACookie() throws Exception {
        mvc.perform(post("/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"admin@email.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized()).andExpect(header().doesNotExist("Set-Cookie"));
    }

    @Test
    void rejectsMissingCredentials() throws Exception {
        mvc.perform(post("/login").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAnUnknownEmail() throws Exception {
        mvc.perform(post("/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"nobody@email.com\",\"password\":\"password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsCheckingLoginWithoutACookie() throws Exception {
        mvc.perform(get("/login/check")).andExpect(status().isUnauthorized());
    }

    @Test
    void ignoresUnrelatedCookiesWhenCheckingLogin() throws Exception {
        mvc.perform(get("/login/check").cookie(new Cookie("other", "value")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAnInvalidToken() throws Exception {
        mvc.perform(get("/login/check").cookie(new Cookie("token", "invalid")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsATokenForADeletedMember() throws Exception {
        String token = login();
        jdbcTemplate.update("DELETE FROM member WHERE email = ?", "admin@email.com");
        mvc.perform(get("/login/check").cookie(new Cookie("token", token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requiresLoginWhenNoReservationNameIsProvided() throws Exception {
        Integer before = reservationCount();
        mvc.perform(post("/reservations").contentType(APPLICATION_JSON)
                        .content("{\"date\":\"2024-03-01\",\"time\":1,\"theme\":1}"))
                .andExpect(status().isUnauthorized());
        assertThat(reservationCount()).isEqualTo(before);
    }

    @Test
    void preservesNamedReservationsWithoutALoginCookie() throws Exception {
        mvc.perform(post("/reservations").contentType(APPLICATION_JSON)
                        .content("{\"name\":\"브라운\",\"date\":\"2024-03-01\",\"time\":1,\"theme\":1}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("name").value("브라운"));
    }

    @Test
    void usesTheLoggedInMemberForABlankName() throws Exception {
        mvc.perform(post("/reservations").cookie(new Cookie("token", login()))
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\" \",\"date\":\"2024-03-01\",\"time\":1,\"theme\":1}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("name").value("어드민"));
    }

    @Test
    void rejectsAnUnknownReservationNameWithoutSaving() throws Exception {
        Integer before = reservationCount();
        mvc.perform(post("/reservations").contentType(APPLICATION_JSON)
                        .content("{\"name\":\"없는회원\",\"date\":\"2024-03-01\",\"time\":1,\"theme\":1}"))
                .andExpect(status().isBadRequest());
        assertThat(reservationCount()).isEqualTo(before);
    }

    @Test
    void clearsTheLoginCookieOnLogout() throws Exception {
        mvc.perform(post("/logout").cookie(new Cookie("token", login())))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")))
                .andExpect(header().string("Set-Cookie", containsString("Path=/")));
    }

    private String login() throws Exception {
        String cookie = mvc.perform(post("/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"admin@email.com\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("Path=/")))
                .andReturn().getResponse().getHeader("Set-Cookie");
        return cookie.split(";", 2)[0].split("=", 2)[1];
    }

    private Integer reservationCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reservation", Integer.class);
    }
}
