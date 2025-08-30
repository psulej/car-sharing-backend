package psulej.dev.carsharing.account.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.stream.Collectors;

public class JwtTokenGenerator {

    private final Algorithm algorithm;
    private final String issuer;
    private final Duration expirationTime;

    public JwtTokenGenerator(SecurityProperties securityProperties) {
        this.issuer = securityProperties.jwt().issuer();
        this.expirationTime = securityProperties.jwt().expirationTime();
        this.algorithm = Algorithm.HMAC256(securityProperties.jwt().secretKey().getBytes());
    }

    public String generateToken(User user) {
        Instant currentTime = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(user.getUsername())
                .withClaim("username", user.getUsername())
                .withClaim("roles", extractRoles(user))
                .withIssuedAt(Date.from(currentTime))
                .withExpiresAt(Date.from(currentTime.plusSeconds(expirationTime.toSeconds())))
                .sign(algorithm);
    }

    private static String extractRoles(final User user) {
        return user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.replaceFirst("ROLE_", ""))
                .collect(Collectors.joining(","));
    }

    public DecodedJWT verify(String token) {
        JWTVerifier verifier = JWT.require(algorithm).withIssuer(issuer).build();
        return verifier.verify(token);
    }
}