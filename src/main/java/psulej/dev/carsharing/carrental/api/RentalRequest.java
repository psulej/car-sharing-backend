package psulej.dev.carsharing.carrental.api;

import java.time.Instant;

public record RentalRequest(
        long carId,
        long clientId,
        Instant rentStart,
        Instant rentEnd
) {
}