package de.bbs2wob.pixeldesaster.Stundenplan.security;

import io.jsonwebtoken.*;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtUtil {

    private final SecretKey key = Jwts.SIG.HS256.key().build();
    private long accessTokenExpiration = 24 * 60 * 60 * 1000; // 24 Stunden Standard
    private long refreshTokenExpiration = 7 * 24 * 60 * 60 * 1000; // 7 Tage Standard

    public void setAccessTokenExpiration(long milliseconds) {
        this.accessTokenExpiration = milliseconds;
    }

    public void setRefreshTokenExpiration(long milliseconds) {
        this.refreshTokenExpiration = milliseconds;
    }

    public String generateAccessToken(String username, String role) {
        if (username == null || role == null) {
            throw new IllegalArgumentException("Username and role cannot be null");
        }
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("type", "ACCESS")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(String username, String role) {
        if (username == null || role == null) {
            throw new IllegalArgumentException("Username and role cannot be null");
        }
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("type", "REFRESH")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(key)
                .compact();
    }

    public Claims validateToken(String token) {
        if (token == null) {
            throw new IllegalArgumentException("Token cannot be null");
        }
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw e;
        } catch (JwtException e) {
            throw new IllegalArgumentException("Invalid JWT token");
        }
    }

    public String extractRole(String token) {
        return validateToken(token).get("role", String.class);
    }

    public String extractUsername(String token) {
        return validateToken(token).getSubject();
    }
}