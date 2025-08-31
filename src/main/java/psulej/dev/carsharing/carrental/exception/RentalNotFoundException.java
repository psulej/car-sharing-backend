package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

import java.util.Map;

public class RentalNotFoundException extends ApplicationException {

    public RentalNotFoundException(long rentalId) {
        super(ApplicationExceptionCode.RENTAL_NOT_FOUND, Map.of("rentalId", rentalId));
    }
}
