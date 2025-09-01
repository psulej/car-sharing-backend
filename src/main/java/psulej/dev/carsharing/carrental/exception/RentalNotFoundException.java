package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

import java.util.Map;

public class RentalNotFoundException extends ApplicationException {

    public RentalNotFoundException(long carId) {
        super(ApplicationExceptionCode.RENTAL_NOT_FOUND, Map.of("carId", carId));
    }
}
