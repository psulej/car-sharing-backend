package psulej.dev.carsharing.carrental.api;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Builder;
import psulej.dev.carsharing.carrental.domain.CarStatus;

import java.math.BigDecimal;

@Builder
public record Car(
        long carId,
        String brand,
        String model,
        @JsonSerialize(using = ToStringSerializer.class)
        BigDecimal pricePerDay,
        CarStatus status
) {}
