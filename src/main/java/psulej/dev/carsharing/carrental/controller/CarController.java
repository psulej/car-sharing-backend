package psulej.dev.carsharing.carrental.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import psulej.dev.carsharing.carrental.api.Car;
import psulej.dev.carsharing.carrental.api.CarRequest;
import psulej.dev.carsharing.carrental.service.CarService;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @GetMapping
    public Page<Car> getAllCars(Pageable pageable) {
        return carService.getAllCars(pageable);
    }

    @GetMapping("/{carId}")
    public Car getCarById(@PathVariable long carId) {
        return carService.getCarById(carId);
    }

    @PostMapping
    public Car addCar(@RequestBody @Valid CarRequest request) {
        return carService.addCar(request);
    }

    @DeleteMapping("/{carId}")
    public void removeCar(@PathVariable long carId) {
        carService.removeCar(carId);
    }
}
