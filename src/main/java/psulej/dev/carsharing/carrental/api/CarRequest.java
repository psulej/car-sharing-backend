package psulej.dev.carsharing.carrental.api;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.deser.std.NumberDeserializers;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CarRequest(
        @NotBlank String brand,
        @NotBlank String model,
        @NotNull @JsonDeserialize(using = NumberDeserializers.BigDecimalDeserializer.class) BigDecimal pricePerDay
) {
}
