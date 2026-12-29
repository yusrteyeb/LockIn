package com.lockin.api.auth;

import com.lockin.api.auth.dto.AuthResponse;
import com.lockin.api.auth.dto.LoginRequest;
import com.lockin.api.auth.dto.RegisterRequest;
import com.lockin.api.auth.dto.UserDto;
import com.lockin.api.config.AuthInterceptor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestAttribute(AuthInterceptor.USER_ID) Long userId) {
        authService.logout(userId);
    }

    @GetMapping("/me")
    public UserDto me(@RequestAttribute(AuthInterceptor.USER_ID) Long userId) {
        return authService.me(userId);
    }
}
