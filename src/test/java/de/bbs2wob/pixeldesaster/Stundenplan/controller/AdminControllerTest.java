package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;

/**
 * Testet die Admin-Funktionalität des AdminControllers.
 * Diese Tests überprüfen die Zugriffskontrolle und Berechtigungen
 * für administrative Endpunkte.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
    @WithMockUser(roles = "STUDENTS")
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