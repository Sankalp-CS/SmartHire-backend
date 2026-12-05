
package com.smarthire.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import com.smarthire.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Service
public class JwtService {

    private final SecretKey secretKey;

    @Value("${jwt.expiration}")
    private long expiration;

    public JwtService(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    // Generate JWT token
    public String generateToken(User user) {

        Date now = new Date();

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", "ROLE_" + user.getRole().name())
                .claim("tokenVersion", user.getTokenVersion())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(secretKey)
                .compact();
    }

    // Extract email from token
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract role from token
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // Check whether token belongs to the given user
    public boolean isTokenValid(String token, User user) {

        Claims claims = extractAllClaims(token);

        String username = claims.getSubject();

        Long tokenVersion = claims.get("tokenVersion", Long.class);

        return username.equals(user.getEmail())
                && tokenVersion != null
                && tokenVersion.equals(user.getTokenVersion())
                && claims.getExpiration().after(new Date());
    }

    // Extract all claims after verifying the signature
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
