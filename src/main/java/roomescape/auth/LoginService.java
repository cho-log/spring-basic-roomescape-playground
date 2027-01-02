package roomescape.auth;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import roomescape.member.Member;
import roomescape.member.MemberDao;

@Service
public class LoginService {
    private final MemberDao memberDao;
    private final JwtTokenProvider tokenProvider;

    public LoginService(MemberDao memberDao, JwtTokenProvider tokenProvider) {
        this.memberDao = memberDao;
        this.tokenProvider = tokenProvider;
    }

    public String login(LoginRequest request) {
        if (request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new AuthenticationException();
        }
        try {
            Member member = memberDao.findByEmailAndPassword(request.email(), request.password());
            return tokenProvider.createToken(member);
        } catch (EmptyResultDataAccessException exception) {
            throw new AuthenticationException();
        }
    }

    public LoginMember findLoginMember(String token) {
        Long memberId = tokenProvider.findMemberId(token);
        try {
            return LoginMember.from(memberDao.findById(memberId));
        } catch (EmptyResultDataAccessException exception) {
            throw new AuthenticationException();
        }
    }
}
