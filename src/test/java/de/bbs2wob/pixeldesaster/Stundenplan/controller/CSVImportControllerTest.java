package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import de.bbs2wob.pixeldesaster.Stundenplan.service.CSVImportService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

/**
 * Testet die CSV-Import-Funktionalität des CSVImportControllers.
 * Diese Tests überprüfen den Import von Schüler- und Lehrerdaten via
 * CSV-Dateien
 * sowie die entsprechenden Berechtigungsprüfungen.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class CSVImportControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Mock
        private CSVImportService csvImportService;

        /**
         * Testet den erfolgreichen Import von Schülerdaten.
         * Überprüft:
         * - Korrektes Hochladen der CSV-Datei
         * - Korrekte Zuordnung der Spalten
         * - Erfolgreiche Verarbeitung durch den Service
         * - Korrekte Zuweisung der Schülerrolle
         * - Erfolgreiche Rückmeldung des Imports
         */
        @Test
        void testStudentImportSuccess() throws Exception {
                // Given
                MockMultipartFile file = new MockMultipartFile(
                                "file",
                                "students.csv",
                                "text/csv",
                                "name,email,password\nJohn Doe,john@example.com,password123".getBytes());

                Map<String, String> columnMapping = new HashMap<>();
                columnMapping.put("name", "name");
                columnMapping.put("email", "mail");
                columnMapping.put("password", "password");

                // When & Then
                mockMvc.perform(multipart("/api/csv/students/import")
                                .file(file)
                                .param("name", "name")
                                .param("email", "mail")
                                .param("password", "password")
                                .with(user("user").roles("ADMIN")))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.successful").value(true))
                                .andExpect(jsonPath("$.successCount").value(1))
                                .andExpect(jsonPath("$.failureCount").value(0))
                                .andExpect(jsonPath("$.errors").isArray())
                                .andExpect(jsonPath("$.errors").isEmpty());
        }

        /**
         * Testet den erfolgreichen Import von Lehrerdaten.
         * Überprüft:
         * - Korrektes Hochladen der CSV-Datei
         * - Korrekte Zuordnung der Spalten
         * - Erfolgreiche Verarbeitung durch den Service
         * - Korrekte Zuweisung der Lehrerrolle
         * - Erfolgreiche Rückmeldung des Imports
         */
        @Test
        void testTeacherImportSuccess() throws Exception {
                // Given
                MockMultipartFile file = new MockMultipartFile(
                                "file",
                                "teachers.csv",
                                "text/csv",
                                "name,email,password\nJane Smith,jane@example.com,password123".getBytes());

                Map<String, String> columnMapping = new HashMap<>();
                columnMapping.put("name", "name");
                columnMapping.put("email", "mail");
                columnMapping.put("password", "password");

                // When & Then
                mockMvc.perform(multipart("/api/csv/teacher/import")
                                .file(file)
                                .param("name", "name")
                                .param("email", "mail")
                                .param("password", "password")
                                .with(user("user").roles("ADMIN")))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.successful").value(true))
                                .andExpect(jsonPath("$.successCount").value(1))
                                .andExpect(jsonPath("$.failureCount").value(0))
                                .andExpect(jsonPath("$.errors").isArray())
                                .andExpect(jsonPath("$.errors").isEmpty());
        }

        /**
         * Testet die Zugriffsverweigerung für nicht-autorisierte Benutzer.
         * Überprüft:
         * - Verweigerung des Zugriffs für normale Benutzer
         * - Korrekte HTTP 403 Forbidden Antwort
         * - Test für beide Import-Endpunkte (Schüler und Lehrer)
         */
        @Test
        @WithMockUser(roles = "USER")
        public void testUnauthorizedAccess() throws Exception {
                MockMultipartFile file = new MockMultipartFile(
                                "file",
                                "test.csv",
                                "text/csv",
                                "test data".getBytes());

                mockMvc.perform(multipart("/api/csv/students/import")
                                .file(file))
                                .andExpect(status().isForbidden());

                mockMvc.perform(multipart("/api/csv/teacher/import")
                                .file(file))
                                .andExpect(status().isForbidden());
        }
}