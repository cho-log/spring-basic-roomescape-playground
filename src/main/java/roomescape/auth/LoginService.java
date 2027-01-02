package roomescape.auth;


import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import roomescape.member.Member;
import roomescape.member.MemberDao;
import roomescape.member.MemberResponse;
import roomescape.member.MemberService;

@Service
public class LoginService {
    private final JwtProvider jwtProvider;
    private final MemberDao memberDao;


    public LoginService(JwtProvider jwtProvider, MemberDao memberDao) {
        this.jwtProvider = jwtProvider;
        this.memberDao = memberDao;
    }

    public String login(LoginRequest request) {
        try {
            Member member = memberDao.findByEmailAndPassword(
                    request.getEmail(), request.getPassword());
            return jwtProvider.createToken(member.getId().toString());
        } catch (
                EmptyResultDataAccessException e) {
            throw new AuthorizationException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
    }

    public LoginMember findLoginMember(String token){
        try {
            Member member = memberDao.findById(Long.valueOf(jwtProvider.getPayload(token)));
            return new LoginMember(member.getId(), member.getName(), member.getEmail(), member.getRole());
        } catch (EmptyResultDataAccessException e) {
            throw new AuthorizationException("존재하지 않는 회원입니다.");
        }
    }
}
