package psulej.dev.carsharing.common.error;

import java.util.Map;

public record ErrorDetails(int status, String error, String message, Map<String, Object> parameters) {

    public ErrorDetails(final int status, final String error, final String message) {
        this(status, error, message, Map.of());
    }
}
