package psulej.dev.carsharing.carrental.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import psulej.dev.carsharing.account.api.LoginRequest;
import psulej.dev.carsharing.account.security.AuthenticationService;
import psulej.dev.carsharing.account.security.SecurityConfiguration;
import psulej.dev.carsharing.carrental.api.Car;
import psulej.dev.carsharing.carrental.api.CarRequest;
import psulej.dev.carsharing.carrental.api.CarSearchCriteria;
import psulej.dev.carsharing.carrental.domain.CarStatus;
import psulej.dev.carsharing.carrental.service.CarService;
import psulej.dev.carsharing.config.SerializationConfiguration;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static psulej.dev.carsharing.utils.HttpHeadersBuilder.withBearerToken;

@WebMvcTest(CarController.class)
@Import({ SecurityConfiguration.class, SerializationConfiguration.class })
@ActiveProfiles("test")
class CarControllerTest {

    @MockitoBean
    private CarService carService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private MockMvc mockMvc;

    @AfterEach
    void tearDown() {
        clearInvocations(carService);
    }

    @Test
    void shouldReturnOkStatusCodeAndPageOfCars() throws Exception {
        when(carService.getCarsPage(any(), any())).thenReturn(
                new PageImpl<>(
                        List.of(
                                Car.builder().carId(1L).brand("BMW").model("X5").pricePerDay(new BigDecimal("300.0")).status(CarStatus.AVAILABLE).build(),
                                Car.builder().carId(2L).brand("BMW").model("X4").pricePerDay(new BigDecimal("250.0")).status(CarStatus.RENTED).build(),
                                Car.builder().carId(3L).brand("BMW").model("X3").pricePerDay(new BigDecimal("200.0")).status(CarStatus.AVAILABLE).build()
                        ),
                        PageRequest.of(0, 3),
                        20
                )
        );

        mockMvc.perform(
                        get("/api/cars?page=0&size=3&phrase=BMW")
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                        {
                          "content": [
                            {
                              "carId": 1,
                              "brand": "BMW",
                              "model": "X5",
                              "pricePerDay": "300.0",
                              "status": "AVAILABLE"
                            },
                            {
                              "carId": 2,
                              "brand": "BMW",
                              "model": "X4",
                              "pricePerDay": "250.0",
                              "status": "RENTED"
                            },
                            {
                              "carId": 3,
                              "brand": "BMW",
                              "model": "X3",
                              "pricePerDay": "200.0",
                              "status": "AVAILABLE"
                            }
                          ],
                          "page": {
                            "size": 3,
                            "number": 0,
                            "totalElements": 20,
                            "totalPages": 7
                          }
                        }
                        """
                ));

        verify(carService).getCarsPage(new CarSearchCriteria("BMW"), PageRequest.of(0, 3, Sort.unsorted()));
    }

    @Test
    void shouldReturnOkStatusCodeAndSingleCar() throws Exception {
        long carId = 1L;
        when(carService.getCarById(carId)).thenReturn(
                Car.builder().carId(carId).brand("BMW").model("X5").pricePerDay(new BigDecimal("300.0")).status(CarStatus.AVAILABLE).build()
        );

        mockMvc.perform(
                        get("/api/cars/{carId}", carId)
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                        {
                          "carId": 1,
                          "brand": "BMW",
                          "model": "X5",
                          "pricePerDay": "300.0",
                          "status": "AVAILABLE"
                        }
                        """
                ));

        verify(carService).getCarById(carId);
    }

    @Test
    void shouldReturnOkStatusCodeAndAddedCar() throws Exception {
        CarRequest request = new CarRequest("BMW", "X5", new BigDecimal("300.0"));
        when(carService.addCar(any())).thenReturn(
                Car.builder().carId(1L).brand(request.brand()).model(request.model()).pricePerDay(request.pricePerDay()).status(CarStatus.AVAILABLE).build()
        );

        mockMvc.perform(
                        post("/api/cars")
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content("""
                                 {
                                   "brand": "BMW",
                                   "model": "X5",
                                   "pricePerDay": 300.0
                                 }
                                 """)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                        {
                          "carId": 1,
                          "brand": "BMW",
                          "model": "X5",
                          "pricePerDay": "300.0",
                          "status": "AVAILABLE"
                        }
                        """
                ));

        verify(carService).addCar(any());
    }

    @Test
    void shouldReturnOkStatusCodeWhenRemovingCar() throws Exception {
        long carId = 1L;
        doNothing().when(carService).removeCar(carId);

        mockMvc.perform(
                        delete("/api/cars/{carId}", carId)
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                )
                .andExpect(status().isNoContent());

        verify(carService).removeCar(carId);
    }

    private String generateJwtToken() {
        return authenticationService.login(new LoginRequest("testuser1", "testuser1-secret")).token();
    }
}
