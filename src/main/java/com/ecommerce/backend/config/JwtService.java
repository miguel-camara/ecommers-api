package com.ecommerce.backend.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMs;
    private final long refreshWindows;

    public JwtService(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.expiration}") long expirationMs,
        @Value("${jwt.refresh}") long refreshWindows
    ) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
        this.refreshWindows = refreshWindows;
    }

    public String generateToken(String email, String role) {
        return Jwts.builder()
            .subject(email)
            .claim("role", role)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationMs))
            .signWith(secretKey)
            .compact();
    }

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        // public boolean isTokenValid(String token) {
        try {
            final String email = extractEmail(token);
            // parseClaims(token);
            // return true;
            return email.equals(userDetails.getUsername());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    // Extract expiration time from the token
    public Instant getExpiration(String token) {
        Claims claims = parseClaims(token);
        Date expirationDate = claims.getExpiration();
        return expirationDate.toInstant(); // Convert Date to Instant for modern time handling
    }

    public boolean isTokenExpired(String token) {
        try {
            Instant expiration = getExpiration(token);
            Instant now = Instant.now(); // Current time in UTC
            return expiration.isBefore(now); // true if expired
        } catch (Exception e) {
            // Handle errors: invalid token (signature, malformed), missing claims, etc.
            // Treat invalid tokens as "expired" for safety
            return true;
        }
    }

    public boolean canTokenBeRenewed(String token) {
        try {
            Claims claims = parseClaims(token);
            Date expiration = claims.getExpiration();
            long currentTime = System.currentTimeMillis();
            return (
                expiration.before(new Date(currentTime)) &&
                expiration.getTime() + refreshWindows > currentTime
            );
        } catch (Exception e) {
            return false;
        }
    }

    public String renewToken(String token, UserDetails userDetails) {
        if (!canTokenBeRenewed(token)) {
            throw new IllegalArgumentException("The JWT couldn't be renewed");
        }
        return generateToken(userDetails.getUsername(), extractRole(token));
    }
}
