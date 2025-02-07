package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import de.bbs2wob.pixeldesaster.Stundenplan.dto.LoginRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.RefreshTokenRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.security.JwtUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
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
@Tag(name = "Authentifizierung", description = "API für Login und Token-Management")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    private static final Logger logger = Logger.getLogger(AuthController.class.getName());

    /**
     * Benutzer-Login: Prüft die Zugangsdaten und gibt ein JWT-Token zurück.
     */
    @Operation(summary = "Benutzer-Login", description = "Authentifiziert einen Benutzer und gibt Access- und Refresh-Token zurück")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Erfolgreiche Authentifizierung", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "Ungültige Anmeldedaten"),
            @ApiResponse(responseCode = "500", description = "Interner Serverfehler")
    })
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {
        logger.info("🔹 Login-Versuch für: " + request.getMail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getMail(), request.getPassword()));

            Object principal = authentication.getPrincipal();
            if (!(principal instanceof UserDetails)) {
                throw new IllegalStateException("Principal ist kein UserDetails-Objekt");
            }
            UserDetails userDetails = (UserDetails) principal;
            String role = Optional.ofNullable(userDetails.getAuthorities().stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Benutzer hat keine Rolle")))
                    .map(Object::toString)
                    .orElseThrow(() -> new RuntimeException("Fehler beim Extrahieren der Rolle"));

            logger.info("✅ Erfolgreiche Authentifizierung für: " + request.getMail() + " mit Rolle: " + role);

            String accessToken = jwtUtil.generateAccessToken(request.getMail(), role);
            String refreshToken = jwtUtil.generateRefreshToken(request.getMail(), role);

            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", accessToken);
            tokens.put("refreshToken", refreshToken);
            return tokens;
        } catch (Exception e) {
            logger.severe("❌ Authentifizierung fehlgeschlagen für: " + request.getMail() + " | Fehler: "
                    + e.getMessage());
            throw e;
        }
    }

    /**
     * Erneuert das Access-Token basierend auf einem gültigen Refresh-Token.
     */
    @Operation(summary = "Token erneuern", description = "Generiert ein neues Access-Token mit einem gültigen Refresh-Token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Neues Access-Token generiert", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "Ungültiges Refresh-Token"),
            @ApiResponse(responseCode = "500", description = "Interner Serverfehler")
    })
    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        logger.info("🔄 Refresh-Token wird überprüft...");

        Claims claims = jwtUtil.validateToken(refreshToken);
        String role = claims.get("role", String.class);
        String newAccessToken = jwtUtil.generateAccessToken(claims.getSubject(), role);

        logger.info("✅ Neues Access-Token für: " + claims.getSubject());

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", newAccessToken);
        return tokens;
    }
}