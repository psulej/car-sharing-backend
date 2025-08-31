package psulej.dev.carsharing.common.error;

import lombok.Getter;

import java.util.Map;

@Getter
public class ApplicationException extends RuntimeException {

    private final ApplicationExceptionCode code;
    private final Map<String, Object> params;

    public ApplicationException(ApplicationExceptionCode code) {
        super("Request couldn't be processed due to error: %s)".formatted(code.name()));
        this.code = code;
        this.params = Map.of();
    }

    public ApplicationException(ApplicationExceptionCode code, Map<String, Object> params) {
        super("Request couldn't be processed due to error: %s (params: %s)".formatted(code.name(), params));
        this.code = code;
        this.params = params;
    }
}
