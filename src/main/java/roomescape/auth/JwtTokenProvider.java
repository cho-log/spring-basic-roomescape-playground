package roomescape.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import roomescape.member.Member;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {
    private static final long ACCESS_TOKEN_EXPIRATION = 1000 * 60 * 15;
    private final SecretKey key;

    public JwtTokenProvider(
            @Value("${roomescape.auth.jwt.secret}") String secretKey
    ) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }

    public String generateToken(Member member) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION);

        return Jwts.builder()
                   .setSubject(member.getId().toString())
                   .claim("name", member.getName())
                   .claim("email", member.getEmail())
                   .claim("role", member.getRole())
                   .setIssuedAt(now)
                   .setExpiration(expiration)
                   .signWith(key)
                   .compact();
    }

    public LoginMember extractLoginMember(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("토큰이 존재하지 않습니다.");
        }

        try {
            Claims claims = Jwts.parserBuilder()
                                .setSigningKey(key)
                                .build()
                                .parseClaimsJws(token)
                                .getBody();

            Long memberId = Long.parseLong(claims.getSubject());

            return new LoginMember(
                    memberId,
                    extractRequiredClaim(claims, "name"),
                    extractRequiredClaim(claims, "email"),
                    extractRequiredClaim(claims, "role")
            );
        } catch (ExpiredJwtException e) {
            throw new UnauthorizedException("만료된 토큰입니다.");
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException("유효하지 않은 토큰입니다.");
        }
    }

    private String extractRequiredClaim(Claims claims, String name) {
        Object value = claims.get(name);

        if (value instanceof String claim && !claim.isBlank()) {
            return claim;
        }

        throw new IllegalArgumentException("필수 회원 정보가 유효하지 않습니다.");
    }
}
