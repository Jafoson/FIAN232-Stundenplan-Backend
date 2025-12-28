package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.LoginRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.RefreshTokenRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testet die Authentifizierungsfunktionen des AuthControllers.
 * Diese Tests überprüfen die Login- und Token-Refresh-Funktionalität.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Mock
        private AuthenticationManager authenticationManager;

        @Mock
        private JwtUtil jwtUtil;

        @Autowired
        private ObjectMapper objectMapper;

        private static final String TEST_EMAIL = "testuser@example.com";
        private static final String TEST_PASSWORD = "password123";
        private static final String TEST_ACCESS_TOKEN = "test.access.token";
        private static final String TEST_REFRESH_TOKEN = "test.refresh.token";
        private static final String TEST_ROLE = "ROLE_USER";

        @BeforeEach
        void setUp() {
                UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                                .username(TEST_EMAIL)
                                .password(TEST_PASSWORD)
                                .authorities(Collections.singletonList(new SimpleGrantedAuthority(TEST_ROLE)))
                                .build();

                Authentication authentication = new UsernamePasswordAuthenticationToken(
                                userDetails,
                                TEST_PASSWORD,
                                Collections.singletonList(new SimpleGrantedAuthority(TEST_ROLE)));

                when(authenticationManager.authenticate(any(Authentication.class)))
                                .thenReturn(authentication);

                when(jwtUtil.generateAccessToken(eq(TEST_EMAIL), eq(TEST_ROLE)))
                                .thenReturn(TEST_ACCESS_TOKEN);
                when(jwtUtil.generateRefreshToken(eq(TEST_EMAIL), eq(TEST_ROLE)))
                                .thenReturn(TEST_REFRESH_TOKEN);

                Claims mockClaims = mock(Claims.class);
                when(mockClaims.getSubject()).thenReturn(TEST_EMAIL);
                when(mockClaims.get("role", String.class)).thenReturn(TEST_ROLE);
                when(jwtUtil.validateToken(TEST_REFRESH_TOKEN))
                                .thenReturn(mockClaims);
                when(jwtUtil.extractUsername(TEST_REFRESH_TOKEN))
                                .thenReturn(TEST_EMAIL);
                when(jwtUtil.extractRole(TEST_REFRESH_TOKEN))
                                .thenReturn(TEST_ROLE);
        }

        /**
         * Testet den erfolgreichen Login-Prozess.
         * Überprüft:
         * - Korrektes Mapping der Anmeldedaten
         * - Erfolgreiche Authentifizierung
         * - Generierung von Access- und Refresh-Token
         * - Korrekte HTTP-Antwort mit beiden Tokens
         */
        @Test
        void loginSuccess() throws Exception {
                LoginRequest loginRequest = new LoginRequest();
                loginRequest.setMail(TEST_EMAIL);
                loginRequest.setPassword(TEST_PASSWORD);

                mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.accessToken").value(TEST_ACCESS_TOKEN))
                                .andExpect(jsonPath("$.refreshToken").value(TEST_REFRESH_TOKEN));
        }

        /**
         * Testet die erfolgreiche Token-Erneuerung.
         * Überprüft:
         * - Validierung des Refresh-Tokens
         * - Generierung eines neuen Access-Tokens
         * - Korrekte HTTP-Antwort mit neuem Access-Token
         */
        @Test
        void refreshTokenSuccess() throws Exception {
                RefreshTokenRequest refreshRequest = new RefreshTokenRequest();
                refreshRequest.setRefreshToken(TEST_REFRESH_TOKEN);

                mockMvc.perform(post("/api/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(refreshRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.accessToken").value(TEST_ACCESS_TOKEN));
        }
}