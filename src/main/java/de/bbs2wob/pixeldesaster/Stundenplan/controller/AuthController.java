package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import de.bbs2wob.pixeldesaster.Stundenplan.dto.AuthRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    private static final Logger logger = Logger.getLogger(AuthController.class.getName());

    /**
     * Benutzer-Login: Prüft die Zugangsdaten und gibt ein JWT-Token zurück.
     */
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody AuthRequest request) {
        logger.info("🔹 Login-Versuch für: " + request.getUsername());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String role = Optional.ofNullable(userDetails.getAuthorities().stream()
                            .findFirst()
                            .orElseThrow(() -> new IllegalArgumentException("Benutzer hat keine Rolle")))
                    .map(Object::toString)
                    .orElseThrow(() -> new RuntimeException("Fehler beim Extrahieren der Rolle"));

            logger.info("✅ Erfolgreiche Authentifizierung für: " + request.getUsername() + " mit Rolle: " + role);

            String accessToken = jwtUtil.generateAccessToken(request.getUsername(), role);
            String refreshToken = jwtUtil.generateRefreshToken(request.getUsername());

            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", accessToken);
            tokens.put("refreshToken", refreshToken);
            return tokens;
        } catch (Exception e) {
            logger.severe("❌ Authentifizierung fehlgeschlagen für: " + request.getUsername() + " | Fehler: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Erneuert das Access-Token basierend auf einem gültigen Refresh-Token.
     */
    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        logger.info("🔄 Refresh-Token wird überprüft...");

        Claims claims = jwtUtil.validateToken(refreshToken);
        String newAccessToken = jwtUtil.generateAccessToken(claims.getSubject(), claims.get("role", String.class));

        logger.info("✅ Neues Access-Token für: " + claims.getSubject());

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", newAccessToken);
        return tokens;
    }
}