package roomescape.member;

import org.springframework.stereotype.Service;
import roomescape.auth.JwtTokenProvider;
import roomescape.member.dto.LoginCheckResponse;
import roomescape.member.dto.LoginRequest;
import roomescape.member.dto.MemberRequest;
import roomescape.member.dto.MemberResponse;

@Service
public class MemberService {
    private MemberDao memberDao;
    private JwtTokenProvider jwtTokenProvider;

    public MemberService(MemberDao memberDao, JwtTokenProvider jwtTokenProvider) {
        this.memberDao = memberDao;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public MemberResponse createMember(MemberRequest memberRequest) {
        Member member = memberDao.save(new Member(memberRequest.getName(), memberRequest.getEmail(), memberRequest.getPassword(), "USER"));
        return new MemberResponse(member.getId(), member.getName(), member.getEmail());
    }

    //이메일 비밀번호로 로그인 시 토큰 발급
    public String login(LoginRequest request) {
        Member member = memberDao.findByEmailAndPassword(request.email(), request.password());
        return jwtTokenProvider.createToken(member);
    }

    //토큰으로 로그인 체크
    public LoginCheckResponse checkLogin(String token) {
        Long memberId = jwtTokenProvider.getMemberId(token);
        Member member = memberDao.findById(memberId);
        return new LoginCheckResponse(member.getName());
    }

}
