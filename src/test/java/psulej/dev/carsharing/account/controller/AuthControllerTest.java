package psulej.dev.carsharing.account.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import psulej.dev.carsharing.account.security.SecurityConfiguration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthenticationController.class)
@Import(SecurityConfiguration.class)
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void givenValidCredentials_shouldReturnOkStatusCodeAndGeneratedToken() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content(
                                        """
                                                {
                                                    "username": "testuser1",
                                                    "password": "testuser1-secret"
                                                }
                                                """
                                )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("token").isNotEmpty());
    }

    @Test
    void givenInvalidCredentials_shouldReturnUnauthorizedStatusCode() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content(
                                        """
                                                {
                                                    "username": "testuser1",
                                                    "password": "invalid-secret"
                                                }
                                                """
                                )
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("token").doesNotExist());
    }
}