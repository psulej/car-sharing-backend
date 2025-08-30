package psulej.dev.carsharing.carrental.service;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlGroup;
import psulej.dev.carsharing.carrental.api.Car;
import psulej.dev.carsharing.carrental.api.CarRequest;
import psulej.dev.carsharing.carrental.domain.CarStatus;
import psulej.dev.carsharing.carrental.exception.CarNotFoundException;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@SqlGroup({
        @Sql(
                statements = "DELETE FROM cars; ALTER SEQUENCE cars_id_seq RESTART WITH 1;",
                executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
        ),
        @Sql(
                statements =
                        """
                            INSERT INTO cars (id, brand, model, price_per_day, status) VALUES 
                            (1, 'BMW', 'X5', 300.0, 'AVAILABLE'),
                            (2, 'Audi', 'A4', 250.0, 'RENTED');
                        """,
                executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
        )
})
class CarServiceTest {

    @Autowired
    private CarService carService;

    @Nested
    class GetAllCarsTest {

        @Test
        void shouldReturnAllCarsPaged() {
            // when
            var page = carService.getAllCars(PageRequest.of(0, 10));

            // then
            List<Car> expectedCars = List.of(
                    new Car(1L, "BMW", "X5", new BigDecimal("300.0"), CarStatus.AVAILABLE),
                    new Car(2L, "Audi", "A4", new BigDecimal("250.0"), CarStatus.RENTED)
            );
            assertThat(page.getContent()).containsExactlyInAnyOrderElementsOf(expectedCars);
        }

        @Test
        void shouldReturnEmptyPageWhenPageOutOfRange() {
            // when
            var page = carService.getAllCars(PageRequest.of(10, 5));

            // then
            assertThat(page.getContent()).isEmpty();
        }
    }

    @Nested
    class GetCarByIdTest {

        @Test
        void shouldReturnCarById() {
            // when
            Car car = carService.getCarById(1L);

            // then
            assertThat(car).isEqualTo(new Car(1L, "BMW", "X5", new BigDecimal("300.0"), CarStatus.AVAILABLE));
        }

        @Test
        void shouldThrowCarNotFoundWhenIdDoesNotExist() {
            // when // then
            assertThatThrownBy(() -> carService.getCarById(999L))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    class AddCarTest {

        @Test
        void shouldAddCar() {
            // given
            CarRequest request = new CarRequest("Mercedes", "CLA", new BigDecimal("200.0"));

            // when
            Car newCar = carService.addCar(request);

            // then
            assertThat(newCar).isEqualTo(new Car(3L, "Mercedes", "CLA", new BigDecimal("200.0"), CarStatus.AVAILABLE));
        }

        @Test
        void shouldAddMultipleCarsWithIncrementedIds() {
            // given
            CarRequest car1 = new CarRequest("Tesla", "Model 3", new BigDecimal("400.0"));
            CarRequest car2 = new CarRequest("Ford", "Mustang", new BigDecimal("350.0"));

            // when
            Car added1 = carService.addCar(car1);
            Car added2 = carService.addCar(car2);

            // then
            assertThat(added1.carId()).isEqualTo(3L);
            assertThat(added2.carId()).isEqualTo(4L);
        }
    }

    @Nested
    class RemoveCarTest {

        @Test
        void shouldRemoveCar() {
            // when
            carService.removeCar(1L);

            // then
            assertThatThrownBy(() -> carService.getCarById(1L))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining("1");
        }

        @Test
        void shouldThrowCarNotFoundWhenRemovingNonExistingCar() {
            // when // then
            assertThatThrownBy(() -> carService.removeCar(999L))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        void shouldThrowCarNotFoundWhenRemovingAlreadyRemovedCar() {
            // when
            carService.removeCar(1L);

            // then
            assertThatThrownBy(() -> carService.removeCar(1L))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining("1");
        }
    }

    @Nested
    class MarkAsRentedTest {

        @Test
        void shouldMarkCarAsRented() {
            // when
            Car updated = carService.markAsRented(1L);

            // then
            assertThat(updated.status()).isEqualTo(CarStatus.RENTED);
        }

        @Test
        void shouldThrowCarNotFoundWhenMarkingNonExistingCarAsRented() {
            // when // then
            assertThatThrownBy(() -> carService.markAsRented(999L))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        void shouldIdempotentlyMarkAlreadyRentedCar() {
            // when
            carService.markAsRented(2L); // already RENTED
            Car updated = carService.getCarById(2L);

            // then
            assertThat(updated.status()).isEqualTo(CarStatus.RENTED);
        }
    }

    @Nested
    class MarkAsAvailableTest {

        @Test
        void shouldMarkCarAsAvailable() {
            // when
            Car updated = carService.markAsAvailable(2L);

            // then
            assertThat(updated.status()).isEqualTo(CarStatus.AVAILABLE);
        }

        @Test
        void shouldThrowCarNotFoundWhenMarkingNonExistingCarAsAvailable() {
            // when // then
            assertThatThrownBy(() -> carService.markAsAvailable(999L))
                    .isInstanceOf(CarNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        void shouldIdempotentlyMarkAlreadyAvailableCar() {
            // when
            carService.markAsAvailable(1L); // already AVAILABLE
            Car updated = carService.getCarById(1L);

            // then
            assertThat(updated.status()).isEqualTo(CarStatus.AVAILABLE);
        }
    }
}
