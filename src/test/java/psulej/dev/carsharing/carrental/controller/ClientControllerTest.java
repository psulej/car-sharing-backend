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
import psulej.dev.carsharing.carrental.api.Client;
import psulej.dev.carsharing.carrental.api.ClientRequest;
import psulej.dev.carsharing.carrental.api.ClientSearchCriteria;
import psulej.dev.carsharing.carrental.service.ClientService;
import psulej.dev.carsharing.config.SerializationConfiguration;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static psulej.dev.carsharing.utils.HttpHeadersBuilder.withBearerToken;

@WebMvcTest(ClientController.class)
@Import({SecurityConfiguration.class, SerializationConfiguration.class})
@ActiveProfiles("test")
class ClientControllerTest {

    @MockitoBean
    private ClientService clientService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private MockMvc mockMvc;

    @AfterEach
    void tearDown() {
        clearInvocations(clientService);
    }

    @Test
    void shouldReturnOkStatusCodeAndPageOfClients() throws Exception {
        when(clientService.getClientsPage(any(), any())).thenReturn(
                new PageImpl<>(
                        List.of(
                                new Client(1L, "John", "Doe", "john@example.com"),
                                new Client(2L, "Jane", "Smith", "jane@example.com")
                        ),
                        PageRequest.of(0, 2),
                        10
                )
        );

        mockMvc.perform(
                        get("/api/clients?page=0&size=2&phrase=@example")
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                                {
                                  "content": [
                                    {
                                      "clientId": 1,
                                      "firstName": "John",
                                      "lastName": "Doe",
                                      "email": "john@example.com"
                                    },
                                    {
                                      "clientId": 2,
                                      "firstName": "Jane",
                                      "lastName": "Smith",
                                      "email": "jane@example.com"
                                    }
                                  ],
                                  "page": {
                                    "size": 2,
                                    "number": 0,
                                    "totalElements": 10,
                                    "totalPages": 5
                                  }
                                }
                                """
                ));

        verify(clientService).getClientsPage(new ClientSearchCriteria("@example"), PageRequest.of(0, 2, Sort.unsorted()));
    }

    @Test
    void shouldReturnOkStatusCodeAndSingleClient() throws Exception {
        long clientId = 1L;
        when(clientService.getClientById(clientId)).thenReturn(
                new Client(clientId, "John", "Doe", "john@example.com")
        );

        mockMvc.perform(
                        get("/api/clients/{clientId}", clientId)
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                                {
                                  "clientId": 1,
                                  "firstName": "John",
                                  "lastName": "Doe",
                                  "email": "john@example.com"
                                }
                                """
                ));

        verify(clientService).getClientById(clientId);
    }

    @Test
    void shouldReturnOkStatusCodeAndAddedClient() throws Exception {
        ClientRequest request = new ClientRequest("John", "Doe", "john@example.com");
        when(clientService.addClient(any())).thenReturn(
                new Client(1L, request.firstName(), request.lastName(), request.email())
        );

        mockMvc.perform(
                        post("/api/clients")
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content("""
                                        {
                                          "firstName": "John",
                                          "lastName": "Doe",
                                          "email": "john@example.com"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                                {
                                  "clientId": 1,
                                  "firstName": "John",
                                  "lastName": "Doe",
                                  "email": "john@example.com"
                                }
                                """
                ));

        verify(clientService).addClient(any());
    }

    @Test
    void shouldReturnOkStatusCodeAndUpdatedClient() throws Exception {
        long clientId = 1L;
        ClientRequest request = new ClientRequest("John", "Doe", "john@example.com");
        when(clientService.updateClient(eq(clientId), any())).thenReturn(
                new Client(clientId, request.firstName(), request.lastName(), request.email())
        );

        mockMvc.perform(
                        put("/api/clients/{clientId}", clientId)
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content("""
                                        {
                                          "firstName": "John",
                                          "lastName": "Doe",
                                          "email": "john@example.com"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                                {
                                  "clientId": 1,
                                  "firstName": "John",
                                  "lastName": "Doe",
                                  "email": "john@example.com"
                                }
                                """
                ));

        verify(clientService).updateClient(eq(clientId), any());
    }

    @Test
    void shouldReturnOkStatusCodeWhenRemovingClient() throws Exception {
        long clientId = 1L;
        doNothing().when(clientService).removeClient(clientId);

        mockMvc.perform(
                        delete("/api/clients/{clientId}", clientId)
                                .headers(withBearerToken(generateJwtToken()))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                )
                .andExpect(status().isNoContent());

        verify(clientService).removeClient(clientId);
    }

    private String generateJwtToken() {
        return authenticationService.login(new LoginRequest("testuser1", "testuser1-secret")).token();
    }
}
