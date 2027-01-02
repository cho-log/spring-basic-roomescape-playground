package roomescape.auth;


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
    private final MemberService memberService;


    public LoginService(JwtProvider jwtProvider, MemberDao memberDao, MemberService memberService) {
        this.jwtProvider = jwtProvider;
        this.memberDao = memberDao;
        this.memberService=memberService;
    }

    public String login(LoginRequest request){
        Member member = memberDao.findByEmailAndPassword(
                request.getEmail(), request.getPassword());
        return jwtProvider.createToken(member.getId().toString());
    }

    public MemberResponse findMemberByToken(String token){
        Long memberId = Long.valueOf(jwtProvider.getPayload(token));
        return memberService.findMemberById(memberId);
    }

    public LoginMember findLoginMember(String token){
        Member member = memberDao.findById(Long.valueOf(jwtProvider.getPayload(token)));
        return new LoginMember(member.getId(), member.getName(), member.getEmail(), member.getRole());
    }
}
