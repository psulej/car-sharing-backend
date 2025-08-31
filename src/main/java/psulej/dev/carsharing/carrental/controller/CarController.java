package psulej.dev.carsharing.carrental.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import psulej.dev.carsharing.carrental.api.Car;
import psulej.dev.carsharing.carrental.api.CarRequest;
import psulej.dev.carsharing.carrental.api.CarSearchCriteria;
import psulej.dev.carsharing.carrental.service.CarService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
@Validated
public class CarController {

    private final CarService carService;

    @GetMapping
    public ResponseEntity<Page<Car>> getCarsPage(CarSearchCriteria searchCriteria, Pageable pageable) {
        return ResponseEntity.ok(carService.getCarsPage(searchCriteria, pageable));
    }

    @GetMapping("/{carId}")
    public ResponseEntity<Car> getCarById(@PathVariable long carId) {
        return ResponseEntity.ok(carService.getCarById(carId));
    }

    @PostMapping
    public ResponseEntity<Car> addCar(@Valid @RequestBody CarRequest request) {
        return ResponseEntity.ok(carService.addCar(request));
    }

    @PutMapping("/{carId}")
    public ResponseEntity<Car> updateCar(
            @PathVariable long carId,
            @Valid @RequestBody CarRequest request
    ) {
        return ResponseEntity.ok(carService.updateCar(carId, request));
    }

    @DeleteMapping("/{carId}")
    public ResponseEntity<Void> removeCar(@PathVariable long carId) {
        carService.removeCar(carId);
        return ResponseEntity.noContent().build();
    }
}
