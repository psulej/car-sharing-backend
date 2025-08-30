package psulej.dev.carsharing.account.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@ConfigurationProperties("security")
public record SecurityProperties(Set<User> users, Cors cors, Jwt jwt) {

    record User(String username, String password, UserRole role) {

    }

    record Cors(List<String> allowedOrigins) {

    }

    record Jwt(String issuer, String secretKey, Duration expirationTime) {


    }
}
