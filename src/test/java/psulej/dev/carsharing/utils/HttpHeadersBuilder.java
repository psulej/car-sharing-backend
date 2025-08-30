package psulej.dev.carsharing.utils;

import org.springframework.http.HttpHeaders;

public class HttpHeadersBuilder {

    private HttpHeadersBuilder() {
        throw new IllegalStateException();
    }

    public static HttpHeaders withBearerToken(String token) {
        final HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setBearerAuth(token);
        return httpHeaders;
    }
}
