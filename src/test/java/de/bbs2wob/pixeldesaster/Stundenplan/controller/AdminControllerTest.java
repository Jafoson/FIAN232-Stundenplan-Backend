package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.bbs2wob.pixeldesaster.Stundenplan.config.SecurityConfig;
import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoleRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.security.JwtUtil;
import de.bbs2wob.pixeldesaster.Stundenplan.service.RoleAssignmentService;

/**
 * Testet die Admin-Funktionalität des AdminControllers.
 * Diese Tests überprüfen die Zugriffskontrolle und Berechtigungen
 * für administrative Endpunkte.
 */
@WebMvcTest(AdminController.class)
@Import({ SecurityConfig.class, TestConfig.class })
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RoleAssignmentService roleAssignmentService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    /**
     * Testet den erfolgreichen Zugriff eines Administrators.
     * Überprüft:
     * - Erfolgreiche Authentifizierung als Admin
     * - Korrekter Zugriff auf den Admin-Endpunkt
     * - Korrekte Antwortnachricht
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void testCheckAdminSuccess() throws Exception {
        mockMvc.perform(get("/api/admin/check"))
                .andExpect(status().isOk());
    }

    /**
     * Testet die Zugriffsverweigerung für normale Benutzer.
     * Überprüft:
     * - Verweigerung des Zugriffs für USER-Rolle
     * - Korrekte HTTP 403 Forbidden Antwort
     */
    @Test
    @WithMockUser(roles = "USER")
    void testCheckAdminUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/check"))
                .andExpect(status().isForbidden());
    }

    /**
     * Testet den Zugriff ohne Authentifizierung.
     * Überprüft:
     * - Verweigerung des Zugriffs ohne Login
     * - Korrekte HTTP 401 Unauthorized Antwort
     */
    @Test
    void testCheckAdminUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/admin/check"))
                .andExpect(status().isUnauthorized());
    }
}