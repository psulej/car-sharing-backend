package psulej.dev.carsharing.account.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import psulej.dev.carsharing.account.api.LoginRequest;
import psulej.dev.carsharing.account.api.TokenResponse;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenGenerator jwtTokenGenerator;

    public TokenResponse login(LoginRequest request) throws AuthenticationException {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User could not be authenticated");
        }

        Assert.isTrue(
                authentication instanceof UsernamePasswordAuthenticationToken,
                "Unsupported authentication: %s".formatted(authentication.getClass())
        );
        final Object principal = authentication.getPrincipal();
        Assert.isTrue(
                principal instanceof User,
                "Unsupported principal: %s".formatted(principal.getClass())
        );

        return generateToken((User) principal);
    }

    private TokenResponse generateToken(final User user) {
        final String generatedToken = jwtTokenGenerator.generateToken(user);
        return TokenResponse.of(generatedToken);
    }
}
