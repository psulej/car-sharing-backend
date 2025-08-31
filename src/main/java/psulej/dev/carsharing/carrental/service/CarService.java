package psulej.dev.carsharing.carrental.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import psulej.dev.carsharing.carrental.api.Car;
import psulej.dev.carsharing.carrental.api.CarRequest;
import psulej.dev.carsharing.carrental.api.CarSearchCriteria;
import psulej.dev.carsharing.carrental.domain.CarEntity;
import psulej.dev.carsharing.carrental.domain.CarStatus;
import psulej.dev.carsharing.carrental.exception.CarNotFoundException;
import psulej.dev.carsharing.carrental.repository.CarRepository;

import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;

    @Transactional(readOnly = true)
    public Car getCarById(long carId) {
        return carRepository.findById(carId)
                .map(this::map)
                .orElseThrow(() -> new CarNotFoundException(carId));
    }

    @Transactional(readOnly = true)
    public Page<Car> getCarsPage(final CarSearchCriteria searchCriteria, Pageable pageable) {
        Specification<CarEntity> specification = createSearchCriteriaSpecification(searchCriteria);
        return carRepository.findAll(specification, pageable).map(this::map);
    }

    @Transactional
    public Car addCar(CarRequest request) {
        CarEntity entity = CarEntity.builder()
                .brand(request.brand())
                .model(request.model())
                .pricePerDay(request.pricePerDay())
                .status(CarStatus.AVAILABLE)
                .build();
        return map(carRepository.save(entity));
    }

    @Transactional
    public Car updateCar(long carId, CarRequest request) {
        CarEntity updated = carRepository.findById(carId)
                .map(car -> car.toBuilder()
                        .brand(request.brand())
                        .model(request.model())
                        .pricePerDay(request.pricePerDay())
                        .build())
                .orElseThrow(() -> new CarNotFoundException(carId));
        return map(carRepository.save(updated));
    }

    @Transactional
    public void removeCar(long carId) {
        CarEntity entity = carRepository.findById(carId)
                .orElseThrow(() -> new CarNotFoundException(carId));
        carRepository.delete(entity);
    }

    @Transactional
    public Car markAsRented(long carId) {
        CarEntity updated = carRepository.findById(carId)
                .map(car -> car.toBuilder().status(CarStatus.RENTED).build())
                .orElseThrow(() -> new CarNotFoundException(carId));
        return map(carRepository.save(updated));
    }

    @Transactional
    public Car markAsAvailable(long carId) {
        CarEntity updated = carRepository.findById(carId)
                .map(car -> car.toBuilder().status(CarStatus.AVAILABLE).build())
                .orElseThrow(() -> new CarNotFoundException(carId));
        return map(carRepository.save(updated));
    }

    private Car map(CarEntity entity) {
        return new Car(
                entity.getId(),
                entity.getBrand(),
                entity.getModel(),
                entity.getPricePerDay().setScale(1, RoundingMode.HALF_UP),
                entity.getStatus()
        );
    }

    private Specification<CarEntity> createSearchCriteriaSpecification(final CarSearchCriteria searchCriteria) {
        return (root, query, cb) -> {
            if (StringUtils.hasText(searchCriteria.phrase())) {
                String pattern = "%" + searchCriteria.phrase().toLowerCase() + "%";
                return cb.or(
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("model")), pattern)
                );
            }
            return cb.conjunction();
        };
    }
}
