package psulej.dev.carsharing.carrental.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import psulej.dev.carsharing.carrental.api.Rental;
import psulej.dev.carsharing.carrental.api.RentalRequest;
import psulej.dev.carsharing.carrental.domain.CarEntity;
import psulej.dev.carsharing.carrental.domain.CarStatus;
import psulej.dev.carsharing.carrental.domain.ClientEntity;
import psulej.dev.carsharing.carrental.domain.RentalEntity;
import psulej.dev.carsharing.carrental.exception.*;
import psulej.dev.carsharing.carrental.repository.CarRepository;
import psulej.dev.carsharing.carrental.repository.ClientRepository;
import psulej.dev.carsharing.carrental.repository.RentalRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public Rental getRentalById(long rentalId) {
        return rentalRepository.findById(rentalId)
                .map(this::map)
                .orElseThrow(() -> new RentalNotFoundException(rentalId));
    }

    @Transactional
    public Rental createRental(RentalRequest request) {
        CarEntity car = carRepository.findByIdWithLock(request.carId())
                .orElseThrow(() -> new CarNotFoundException(request.carId()));

        if (car.getStatus() == CarStatus.RENTED) {
            throw new RentalConflictException(request.carId());
        }

        ClientEntity client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ClientNotFoundException(request.clientId()));

        long hours = Duration.between(request.rentStart(), request.rentEnd()).toHours();
        if (hours <= 0) {
            throw new InvalidRentalRange(request.rentStart(), request.rentEnd());
        }

        BigDecimal daysDecimal = BigDecimal.valueOf(hours).divide(BigDecimal.valueOf(24), 2, RoundingMode.HALF_UP);
        BigDecimal totalPrice = car.getPricePerDay().multiply(daysDecimal);

        RentalEntity rental = RentalEntity.builder()
                .car(car)
                .client(client)
                .rentStart(request.rentStart())
                .rentEnd(request.rentEnd())
                .totalPrice(totalPrice)
                .build();

        car.setStatus(CarStatus.RENTED);
        carRepository.save(car);

        RentalEntity saved = rentalRepository.save(rental);
        return map(saved);
    }


    private Rental map(RentalEntity entity) {
        return new Rental(
                entity.getId(),
                entity.getCar().getId(),
                entity.getClient().getId(),
                entity.getRentStart(),
                entity.getRentEnd(),
                entity.getTotalPrice().setScale(1, RoundingMode.HALF_UP)
        );
    }
}

