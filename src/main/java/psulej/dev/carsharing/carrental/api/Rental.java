package psulej.dev.carsharing.carrental.api;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

@Builder
public record Rental(
        long rentalId,
        long carId,
        long clientId,
        @NotNull Instant rentStart,
        @NotNull Instant rentEnd,
        @NotNull @JsonSerialize(using = ToStringSerializer.class) BigDecimal totalPrice
) {}
