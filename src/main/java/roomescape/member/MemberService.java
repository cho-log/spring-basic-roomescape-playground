package roomescape.member;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class MemberService {
    private final long ACCESS_TOKEN_EXPIRATION = 1000 * 60 * 15;

    private MemberDao memberDao;
    private final SecretKey key;

    public MemberService(
            MemberDao memberDao,
            @Value("${roomescape.auth.jwt.secret}") String secretKey
    ) {
        this.memberDao = memberDao;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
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

        Date now = new Date();
        Date expiration = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION);

        String accessToken = Jwts.builder()
                                 .setSubject(member.getId().toString())
                                 .setIssuedAt(now)
                                 .setExpiration(expiration)
                                 .signWith(key)
                                 .compact();

        return accessToken;
    }
}
