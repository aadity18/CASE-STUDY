package com.hms.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final String SECRET_KEY = "8k9pL2mQ7rT4vX5zY1cB3nF6hJ0wA8dE9gK2oP5sU7tW4xZ1yC3bN6fH8jM0qR5";
    private final long expirationTime = 1000 * 60 * 60;

    private final SecretKeySpec key = new SecretKeySpec(
            SECRET_KEY.getBytes(StandardCharsets.UTF_8),
            "HmacSHA256"
    );

    public String generateToken(String staffcode, String role) {
        return Jwts.builder()
                .setSubject(staffcode)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .claim("role", role)
                .signWith(key)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    public String extractStaffCode(String token) {
        return Jwts.parser().setSigningKey(key).build().parseClaimsJws(token)
                .getBody().getSubject();
    }

    public String extractRole(String token) {
        return Jwts.parser().setSigningKey(key).build().parseClaimsJws(token)
                .getBody().get("role", String.class);
    }
}
