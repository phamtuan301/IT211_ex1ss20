package com.example.ex1ss20.security;

import com.example.ex1ss20.dto.request.LoginRequest;
import com.example.ex1ss20.dto.request.RefreshRequest;
import com.example.ex1ss20.dto.response.AuthResponse;
import com.example.ex1ss20.entity.Employee;
import com.example.ex1ss20.entity.Token;
import com.example.ex1ss20.entity.TokenType;
import com.example.ex1ss20.repository.EmployeeRepository;
import com.example.ex1ss20.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee =
                employeeRepository.findByUsername(
                        request.getUsername()
                ).orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(employee);

        String refreshToken =
                jwtService.generateRefreshToken(employee);

        saveToken(employee, accessToken, TokenType.ACCESS);
        saveToken(employee, refreshToken, TokenType.REFRESH);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    private void saveToken(
            Employee employee,
            String tokenValue,
            TokenType type
    ) {

        Token token = Token.builder()
                .employee(employee)
                .tokenValue(tokenValue)
                .tokenType(type)
                .expired(false)
                .revoked(false)
                .build();

        tokenRepository.save(token);
    }
    public AuthResponse refreshToken(
            RefreshRequest request
    ) {

        Token token =
                tokenRepository.findByTokenValue(
                        request.getRefreshToken()
                ).orElseThrow();

        if (token.getRevoked()
                || token.getExpired()) {

            throw new RuntimeException("Refresh token invalid");
        }

        Employee employee = token.getEmployee();

        String newAccessToken =
                jwtService.generateAccessToken(employee);

        saveToken(
                employee,
                newAccessToken,
                TokenType.ACCESS
        );

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .build();
    }
    public void logout(String username) {

        Employee employee =
                employeeRepository.findByUsername(username)
                        .orElseThrow();

        List<Token> validTokens =
                tokenRepository
                        .findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(
                                employee.getId()
                        );

        validTokens.stream()
                .peek(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                })
                .toList();

        tokenRepository.saveAll(validTokens);

        SecurityContextHolder.clearContext();
    }
}