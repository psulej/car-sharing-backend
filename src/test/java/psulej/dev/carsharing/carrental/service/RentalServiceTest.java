package psulej.dev.carsharing.carrental.service;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlGroup;
import psulej.dev.carsharing.TestcontainersConfiguration;
import psulej.dev.carsharing.carrental.api.Rental;
import psulej.dev.carsharing.carrental.api.RentalRequest;
import psulej.dev.carsharing.carrental.domain.CarStatus;
import psulej.dev.carsharing.carrental.exception.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@SqlGroup({
        @Sql(
                statements =
                        // @formatter:off
                        """
                            INSERT INTO car (id, brand, model, price_per_day, status) VALUES 
                            (5, 'BMW', 'X5', 300.0, 'AVAILABLE'),
                            (6, 'Audi', 'A4', 250.0, 'AVAILABLE'),
                            (7, 'Tesla', 'Model 3', 200.0, 'RENTED');

                            INSERT INTO client (id, first_name, last_name, email) VALUES 
                            (7, 'John', 'Doe', 'john.doe@example.com'),
                            (8, 'Jane', 'Smith', 'jane.smith@example.com');

                            INSERT INTO rental (id, car_id, client_id, rent_start, rent_end, total_price) VALUES
                            (10, 5, 7, '2025-09-01T10:00:00Z', '2025-09-03T10:00:00Z', 600.00);
                        """,
                // @formatter:on
                executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
        ),
        @Sql(
                statements =
                        // @formatter:off
                        """
                            DELETE FROM rental; 
                            DELETE FROM car; 
                            DELETE FROM client;
                            ALTER SEQUENCE rental_id_seq RESTART WITH 1;
                            ALTER SEQUENCE car_id_seq RESTART WITH 1;
                            ALTER SEQUENCE client_id_seq RESTART WITH 1;
                        """,
                // @formatter:on
                executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
        ),
})
class RentalServiceTest {

    @Autowired
    private RentalService rentalService;


    @Autowired
    private CarService carService;

    @Nested
    class GetRentalByIdTest {

        @Test
        void shouldReturnRentalById() {
            // when
            Rental fetched = rentalService.getRentalByCarId(5L);

            assertThat(fetched).isEqualTo(new Rental(
                    10L,
                    5L,
                    7L,
                    Instant.parse("2025-09-01T10:00:00Z"),
                    Instant.parse("2025-09-03T10:00:00Z"),
                    new BigDecimal("600.00").setScale(1, RoundingMode.HALF_UP)
            ));
        }

        @Test
        void shouldThrowWhenRentalDoesNotExist() {
            assertThatThrownBy(() -> rentalService.getRentalByCarId(999L))
                    .isInstanceOf(RentalNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    class CreateRentalTest {

        @Test
        void shouldCreateRentalForFullDays() {
            RentalRequest request = new RentalRequest(
                    6L,
                    8L,
                    Instant.parse("2025-09-05T10:00:00Z"),
                    Instant.parse("2025-09-07T10:00:00Z")
            );

            Rental rental = rentalService.createRental(request);

            assertThat(rental.totalPrice()).isEqualTo(new BigDecimal("500.00").setScale(1, RoundingMode.HALF_UP));
        }

        @Test
        void shouldCreateRentalForPartialDay() {
            RentalRequest request = new RentalRequest(
                    6L,
                    8L,
                    Instant.parse("2025-09-05T10:00:00Z"),
                    Instant.parse("2025-09-06T16:00:00Z")
            );

            Rental rental = rentalService.createRental(request);

            assertThat(rental.totalPrice()).isEqualTo(new BigDecimal("312.50").setScale(1, RoundingMode.HALF_UP));
        }

        @Test
        void shouldThrowWhenCarNotFound() {
            RentalRequest request = new RentalRequest(
                    999L,
                    7L,
                    Instant.parse("2025-09-05T10:00:00Z"),
                    Instant.parse("2025-09-06T10:00:00Z")
            );

            assertThatThrownBy(() -> rentalService.createRental(request))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        void shouldThrowWhenClientNotFound() {
            RentalRequest request = new RentalRequest(
                    6L,
                    999L,
                    Instant.parse("2025-09-05T10:00:00Z"),
                    Instant.parse("2025-09-06T10:00:00Z")
            );

            assertThatThrownBy(() -> rentalService.createRental(request))
                    .isInstanceOf(ClientNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        void shouldThrowWhenCarAlreadyRented() {
            RentalRequest request1 = new RentalRequest(
                    6L,
                    7L,
                    Instant.parse("2025-09-05T10:00:00Z"),
                    Instant.parse("2025-09-06T10:00:00Z")
            );
            rentalService.createRental(request1);

            RentalRequest request2 = new RentalRequest(
                    6L,
                    8L,
                    Instant.parse("2025-09-07T10:00:00Z"),
                    Instant.parse("2025-09-08T10:00:00Z")
            );

            assertThatThrownBy(() -> rentalService.createRental(request2))
                    .isInstanceOf(RentalConflictException.class)
                    .hasMessageContaining("6");
        }

        @Test
        void shouldThrowForInvalidRentalRange() {
            RentalRequest request = new RentalRequest(
                    6L,
                    7L,
                    Instant.parse("2025-09-07T10:00:00Z"),
                    Instant.parse("2025-09-06T10:00:00Z")
            );

            assertThatThrownBy(() -> rentalService.createRental(request))
                    .isInstanceOf(InvalidRentalRange.class);
        }
    }

    @Nested
    class FinishRentalTest {

        @Test
        void shouldFinishRentalSuccessfully() {
            // given
            long carId = 5L;

            Rental rentalBefore = rentalService.getRentalByCarId(carId);
            assertThat(rentalBefore).isNotNull();

            // when
            rentalService.finishRental(carId);

            // then
            assertThatThrownBy(() -> rentalService.getRentalByCarId(carId))
                    .isInstanceOf(RentalNotFoundException.class)
                    .hasMessageContaining(String.valueOf(carId));

            assertThat(carService.getCarById(carId).status()).isEqualTo(CarStatus.AVAILABLE);
        }

        @Test
        void shouldThrowWhenCarDoesNotExist() {
            // given
            long carId = 999L;

            // when / then
            assertThatThrownBy(() -> rentalService.finishRental(carId))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining(String.valueOf(carId));
        }
    }
}
