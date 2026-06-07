package com.example.ex1ss20.security;

import com.example.ex1ss20.entity.Employee;
import com.example.ex1ss20.entity.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    private Key getSignInKey() {
        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );
    }

    public String generateAccessToken(Employee employee) {

        List<String> roles =
                employee.getRoles()
                        .stream()
                        .map(Role::getRoleName)
                        .toList();

        return Jwts.builder()
                .subject(employee.getUsername())
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis()
                                + 15 * 60 * 1000)
                )
                .signWith(getSignInKey())
                .compact();
    }

    public String generateRefreshToken(Employee employee) {

        return Jwts.builder()
                .subject(employee.getUsername())
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis()
                                + 7L * 24 * 60 * 60 * 1000)
                )
                .signWith(getSignInKey())
                .compact();
    }

    public String extractUsername(String token) {

        return Jwts.parser()
                .verifyWith((SecretKey) getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isTokenValid(String token, UserDetails user) {

        String username = extractUsername(token);

        return username.equals(user.getUsername());
    }
}
