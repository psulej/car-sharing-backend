package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

import java.util.Map;

public class CarNotFoundException extends ApplicationException {

    public CarNotFoundException(long carId) {
        super(ApplicationExceptionCode.CAR_NOT_FOUND, Map.of("carId", carId));
    }
}
