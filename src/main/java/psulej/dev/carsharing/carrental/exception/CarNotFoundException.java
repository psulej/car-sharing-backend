package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

public class CarNotFoundException extends ApplicationException {

    public CarNotFoundException() {
        super(ApplicationExceptionCode.CAR_NOT_FOUND_EXCEPTION);
    }
}
