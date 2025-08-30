package psulej.dev.carsharing.common.error;

import lombok.Getter;

@Getter
public class ApplicationException extends RuntimeException {

    private final ApplicationExceptionCode code;

    public ApplicationException(ApplicationExceptionCode code) {
        super("Request couldn't be processed due to error: %s".formatted(code.name()));
        this.code = code;
    }
}
