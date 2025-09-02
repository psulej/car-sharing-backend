package psulej.dev.carsharing.carrental.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import psulej.dev.carsharing.carrental.api.Rental;
import psulej.dev.carsharing.carrental.api.RentalRequest;
import psulej.dev.carsharing.carrental.service.RentalService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
@Validated
public class RentalController {

    private final RentalService rentalService;

    @GetMapping("/cars/{carId}")
    public ResponseEntity<Rental> getRentalByCarId(@PathVariable long carId) {
        return ResponseEntity.ok(rentalService.getRentalByCarId(carId));
    }

    @PostMapping
    public ResponseEntity<Rental> createRental(@Valid @RequestBody RentalRequest request) {
        return ResponseEntity.ok(rentalService.createRental(request));
    }

    @PostMapping("/{carId}")
    public ResponseEntity<Void> finishRental(@PathVariable long carId) {
        rentalService.finishRental(carId);
        return ResponseEntity.ok().build();
    }
}

