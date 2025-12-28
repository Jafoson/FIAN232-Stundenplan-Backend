package de.bbs2wob.pixeldesaster.Stundenplan.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die JWT-Funktionalitäten der JwtUtil-Klasse.
 */
public class JwtUtilTest {

    private JwtUtil jwtUtil;
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_ROLE = "ROLE_USER";
    private static final long SHORT_EXPIRATION = 2000; // 2 Sekunden für Tests

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        jwtUtil.setSecret("testSecretKeyForTestingPurposesOnly12345678901234567890");
        jwtUtil.setAccessTokenExpiration(SHORT_EXPIRATION);
        jwtUtil.setRefreshTokenExpiration(SHORT_EXPIRATION);
    }

    /**
     * Testet die Generierung eines Access-Tokens.
     */
    @Test
    void testGenerateAccessToken() {
        String token = jwtUtil.generateAccessToken(TEST_USERNAME, TEST_ROLE);

        assertNotNull(token);
        assertTrue(token.length() > 0);

        Claims claims = jwtUtil.validateToken(token);
        assertEquals(TEST_USERNAME, claims.getSubject());
        assertEquals(TEST_ROLE, claims.get("role"));
    }

    /**
     * Testet die Generierung eines Refresh-Tokens.
     */
    @Test
    void testGenerateRefreshToken() {
        String token = jwtUtil.generateRefreshToken(TEST_USERNAME, TEST_ROLE);

        assertNotNull(token);
        assertTrue(token.length() > 0);

        Claims claims = jwtUtil.validateToken(token);
        assertEquals(TEST_USERNAME, claims.getSubject());
        assertEquals(TEST_ROLE, claims.get("role"));
    }

    /**
     * Testet die Validierung eines gültigen Tokens.
     */
    @Test
    void testValidateValidToken() {
        String token = jwtUtil.generateAccessToken(TEST_USERNAME, TEST_ROLE);
        Claims claims = jwtUtil.validateToken(token);

        assertNotNull(claims);
        assertEquals(TEST_USERNAME, claims.getSubject());
        assertEquals(TEST_ROLE, claims.get("role"));
    }

    /**
     * Testet die Validierung eines ungültigen Tokens.
     */
    @Test
    void testValidateInvalidToken() {
        String invalidToken = "invalid.token.string";

        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.validateToken(invalidToken);
        });
    }

    /**
     * Testet das Extrahieren der Rolle aus einem Token.
     */
    @Test
    void testExtractRole() {
        String token = jwtUtil.generateAccessToken(TEST_USERNAME, TEST_ROLE);
        String extractedRole = jwtUtil.extractRole(token);

        assertEquals(TEST_ROLE, extractedRole);
    }

    /**
     * Testet die Token-Struktur und Inhalte.
     */
    @Test
    void testTokenStructure() {
        String token = jwtUtil.generateAccessToken(TEST_USERNAME, TEST_ROLE);
        Claims claims = jwtUtil.validateToken(token);

        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    /**
     * Testet das Verhalten bei null-Werten.
     */
    @Test
    void testNullValues() {
        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.generateAccessToken(null, TEST_ROLE);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.generateAccessToken(TEST_USERNAME, null);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.generateRefreshToken(null, TEST_ROLE);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.generateRefreshToken(TEST_USERNAME, null);
        });
    }

    /**
     * Testet die Unterscheidung zwischen Access- und Refresh-Tokens.
     */
    @Test
    void testTokenDifferentiation() {
        String accessToken = jwtUtil.generateAccessToken(TEST_USERNAME, TEST_ROLE);
        String refreshToken = jwtUtil.generateRefreshToken(TEST_USERNAME, TEST_ROLE);

        assertNotEquals(accessToken, refreshToken);

        Claims accessClaims = jwtUtil.validateToken(accessToken);
        Claims refreshClaims = jwtUtil.validateToken(refreshToken);

        assertEquals(TEST_ROLE, accessClaims.get("role"));
        assertEquals(TEST_ROLE, refreshClaims.get("role"));
    }

    /**
     * Testet das Ablaufen eines Access-Tokens.
     */
    @Test
    void testAccessTokenExpiration() throws InterruptedException {
        String token = jwtUtil.generateAccessToken(TEST_USERNAME, TEST_ROLE);

        Thread.sleep(SHORT_EXPIRATION + 100);

        assertThrows(ExpiredJwtException.class, () -> {
            jwtUtil.validateToken(token);
        });
    }

    /**
     * Testet das Ablaufen eines Refresh-Tokens.
     */
    @Test
    void testRefreshTokenExpiration() throws InterruptedException {
        String token = jwtUtil.generateRefreshToken(TEST_USERNAME, TEST_ROLE);

        Thread.sleep(SHORT_EXPIRATION + 100);

        assertThrows(ExpiredJwtException.class, () -> {
            jwtUtil.validateToken(token);
        });
    }

    /**
     * Testet, dass ein Token kurz vor Ablauf noch gültig ist.
     */
    @Test
    void testTokenValidBeforeExpiration() throws InterruptedException {
        String token = jwtUtil.generateAccessToken(TEST_USERNAME, TEST_ROLE);

        Thread.sleep(SHORT_EXPIRATION - 1500); // Warte kürzer als die Ablaufzeit

        Claims claims = jwtUtil.validateToken(token);
        assertNotNull(claims);
        assertEquals(TEST_USERNAME, claims.getSubject());
    }
}