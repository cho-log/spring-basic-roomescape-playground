package roomescape.auth;

import org.junit.jupiter.api.Test;
import roomescape.member.Member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {
    private final JwtTokenProvider provider = new JwtTokenProvider();

    @Test
    void readsTheMemberIdFromAnIssuedToken() {
        String token = provider.createToken(new Member(1L, "어드민", "admin@email.com", "ADMIN"));
        assertThat(provider.findMemberId(token)).isEqualTo(1L);
    }

    @Test
    void rejectsTokensIssuedWithADifferentKey() {
        String token = new JwtTokenProvider().createToken(new Member(1L, "어드민", "admin@email.com", "ADMIN"));
        assertThatThrownBy(() -> provider.findMemberId(token)).isInstanceOf(AuthenticationException.class);
    }

    @Test
    void rejectsAnEmptyToken() {
        assertThatThrownBy(() -> provider.findMemberId("")).isInstanceOf(AuthenticationException.class);
    }
}
