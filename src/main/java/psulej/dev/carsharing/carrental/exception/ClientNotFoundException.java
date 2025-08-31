package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

import java.util.Map;

public class ClientNotFoundException extends ApplicationException {

    public ClientNotFoundException(long clientId) {
        super(ApplicationExceptionCode.CLIENT_NOT_FOUND, Map.of("clientId", clientId));
    }
}
