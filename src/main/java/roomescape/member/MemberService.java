package roomescape.member;


import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import roomescape.auth.JwtTokenProvider;

@Service
public class MemberService {
    private final MemberDao memberDao;
    private final JwtTokenProvider jwtTokenProvider;

    public MemberService(
            MemberDao memberDao,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.memberDao = memberDao;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public MemberResponse createMember(MemberRequest memberRequest) {
        Member member = memberDao.save(new Member(memberRequest.getName(), memberRequest.getEmail(), memberRequest.getPassword(), "USER"));
        return new MemberResponse(member.getId(), member.getName(), member.getEmail());
    }

    public String login(String email, String password) {
        Member member;

        try {
            member = memberDao.findByEmailAndPassword(email, password);
        } catch (EmptyResultDataAccessException e) {
            throw new LoginFailedException();
        }

        return jwtTokenProvider.generateToken(member.getId());
    }

    public LoginCheckResponse checkLogin(String token) {
        Long memberId = jwtTokenProvider.extractMemberId(token);

        Member member = memberDao.findById(memberId)
                                 .orElseThrow(() -> new UnauthorizedException(
                                         "인증된 회원이 존재하지 않습니다."
                                 ));

        return new LoginCheckResponse(member.getName());
    }
}
