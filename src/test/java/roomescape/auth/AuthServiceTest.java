package roomescape.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import roomescape.member.Member;
import roomescape.member.MemberDao;

import javax.crypto.SecretKey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

public class AuthServiceTest {
    @Test
    void 토큰의_회원_정보로_DB_조회_없이_로그인_사용자를_생성한다() {
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        String secretKey = Encoders.BASE64.encode(key.getEncoded());
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider(secretKey);
        MemberDao memberDao = mock(MemberDao.class);
        AuthService authService = new AuthService(memberDao, jwtTokenProvider);
        Member member = new Member(1L, "어드민", "admin@email.com", "ADMIN");
        String token = jwtTokenProvider.generateToken(member);

        LoginMember loginMember = authService.getLoginMember(token);

        assertThat(loginMember).isEqualTo(
                new LoginMember(1L, "어드민")
        );
        verifyNoInteractions(memberDao);

        Claims claims = Jwts.parserBuilder()
                            .setSigningKey(key)
                            .build()
                            .parseClaimsJws(token)
                            .getBody();

        assertThat(claims).containsOnlyKeys("sub", "name", "iat", "exp");
    }
}
