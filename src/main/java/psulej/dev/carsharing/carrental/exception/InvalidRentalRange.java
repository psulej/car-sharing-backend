package psulej.dev.carsharing.carrental.exception;

import psulej.dev.carsharing.common.error.ApplicationException;
import psulej.dev.carsharing.common.error.ApplicationExceptionCode;

import java.time.Instant;
import java.util.Map;

public class InvalidRentalRange extends ApplicationException {

    public InvalidRentalRange(Instant rentStart, Instant rentEnd) {
        super(ApplicationExceptionCode.RENTAL_INVALID_RANGE, Map.of("rentStart", rentStart, "rentEnd", rentEnd));
    }
}
