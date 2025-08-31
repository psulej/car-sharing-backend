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

    @GetMapping("/{rentalId}")
    public ResponseEntity<Rental> getRentalById(@PathVariable long rentalId) {
        return ResponseEntity.ok(rentalService.getRentalById(rentalId));
    }

    @PostMapping
    public ResponseEntity<Rental> createRental(@Valid @RequestBody RentalRequest request) {
        return ResponseEntity.ok(rentalService.createRental(request));
    }
}

