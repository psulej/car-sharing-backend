package psulej.dev.carsharing.account.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import psulej.dev.carsharing.account.api.LoginRequest;
import psulej.dev.carsharing.account.api.TokenResponse;
import psulej.dev.carsharing.account.security.AuthenticationService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public TokenResponse login(@RequestBody @Valid LoginRequest request) {
        return authenticationService.login(request);
    }
}
