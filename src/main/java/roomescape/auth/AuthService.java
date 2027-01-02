package roomescape.auth;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import roomescape.member.Member;
import roomescape.member.MemberDao;

@Service
public class AuthService {
    private final MemberDao memberDao;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(MemberDao memberDao, JwtTokenProvider jwtTokenProvider) {
        this.memberDao = memberDao;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public String login(String email, String password) {
        try {
            Member member = memberDao.findByEmailAndPassword(email, password);
            return jwtTokenProvider.createToken(member);
        } catch (EmptyResultDataAccessException e) {
            throw new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
    }

    public Member findMemberByToken(String token) {
        Long memberId = jwtTokenProvider.getMemberId(token);
        try {
            return memberDao.findById(memberId);
        } catch (EmptyResultDataAccessException e) {
            throw new UnauthorizedException("존재하지 않는 회원입니다.");
        }
    }
}
