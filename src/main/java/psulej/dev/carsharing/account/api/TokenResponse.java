package psulej.dev.carsharing.account.api;

public record TokenResponse(String token) {

    public static TokenResponse of(String token) {
        return new TokenResponse(token);
    }
}
