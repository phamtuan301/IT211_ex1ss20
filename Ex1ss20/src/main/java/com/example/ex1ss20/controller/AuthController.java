package com.example.ex1ss20.controller;

import com.example.ex1ss20.dto.request.LoginRequest;
import com.example.ex1ss20.dto.request.RefreshRequest;
import com.example.ex1ss20.dto.response.AuthResponse;
import com.example.ex1ss20.security.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request
    ) {
        return authenticationService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @RequestBody RefreshRequest request
    ) {
        return authenticationService.refreshToken(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            Authentication authentication
    ) {

        authenticationService.logout(
                authentication.getName()
        );

        return ResponseEntity.ok("Logout success");
    }
}
