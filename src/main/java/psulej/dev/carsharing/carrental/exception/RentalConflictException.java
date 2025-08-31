package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

import java.util.Map;

public class RentalConflictException extends ApplicationException {

    public RentalConflictException(long carId) {
        super(ApplicationExceptionCode.RENTAL_CONFLICT, Map.of("carId", carId));
    }
}
