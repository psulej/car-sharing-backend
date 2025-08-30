package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

public class ClientNotFoundException extends ApplicationException {

    public ClientNotFoundException() {
        super(ApplicationExceptionCode.CLIENT_NOT_FOUND_EXCEPTION);
    }
}
