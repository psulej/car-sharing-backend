package psulej.dev.carsharing.carrental.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import psulej.dev.carsharing.account.api.LoginRequest;
import psulej.dev.carsharing.account.security.AuthenticationService;
import psulej.dev.carsharing.account.security.SecurityConfiguration;
import psulej.dev.carsharing.carrental.api.Rental;
import psulej.dev.carsharing.carrental.api.RentalRequest;
import psulej.dev.carsharing.carrental.service.RentalService;
import psulej.dev.carsharing.config.SerializationConfiguration;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static psulej.dev.carsharing.utils.HttpHeadersBuilder.withBearerToken;

@WebMvcTest(RentalController.class)
@Import({ SecurityConfiguration.class, SerializationConfiguration.class })
@ActiveProfiles("test")
class RentalControllerTest {

    @MockitoBean
    private RentalService rentalService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private MockMvc mockMvc;

    @AfterEach
    void tearDown() {
        clearInvocations(rentalService);
    }

    @Test
    void shouldReturnRentalById() throws Exception {
        // given
        Rental rental = new Rental(
                1L,
                1L,
                1L,
                Instant.parse("2025-09-01T10:00:00Z"),
                Instant.parse("2025-09-05T10:00:00Z"),
                new BigDecimal("1200.0")
        );
        when(rentalService.getRentalByCarId(1L)).thenReturn(rental);

        // when / then
        mockMvc.perform(
                        get("/api/rentals/cars/1")
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                        {
                          "rentalId": 1,
                          "carId": 1,
                          "clientId": 1,
                          "rentStart": "2025-09-01T10:00:00Z",
                          "rentEnd": "2025-09-05T10:00:00Z",
                          "totalPrice": "1200.0"
                        }
                        """
                ));
    }

    @Test
    void shouldCreateRental() throws Exception {
        // given
        RentalRequest request = new RentalRequest(
                1L,
                1L,
                Instant.parse("2025-09-01T10:00:00Z"),
                Instant.parse("2025-09-05T10:00:00Z")
        );

        Rental rental = new Rental(
                1L,
                request.carId(),
                request.clientId(),
                request.rentStart(),
                request.rentEnd(),
                new BigDecimal("1200.0")
        );
        when(rentalService.createRental(any(RentalRequest.class))).thenReturn(rental);

        // when / then
        mockMvc.perform(
                        post("/api/rentals")
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "carId": 1,
                                          "clientId": 1,
                                          "rentStart": "2025-09-01T10:00:00Z",
                                          "rentEnd": "2025-09-05T10:00:00Z"
                                        }
                                        """
                                )
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                        {
                          "rentalId": 1,
                          "carId": 1,
                          "clientId": 1,
                          "rentStart": "2025-09-01T10:00:00Z",
                          "rentEnd": "2025-09-05T10:00:00Z",
                          "totalPrice": "1200.0"
                        }
                        """
                ));
    }

    @Test
    void shouldFinishRental() throws Exception {
        // given
        long carId = 10L;

        doNothing().when(rentalService).finishRental(carId);

        // when / then
        mockMvc.perform(
                        post("/api/rentals/{carId}", carId)
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk());
    }


    private String generateJwtToken() {
        return authenticationService.login(new LoginRequest("testuser1", "testuser1-secret")).token();
    }
}
