package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.result.ImportResult;
import de.bbs2wob.pixeldesaster.Stundenplan.service.CSVImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/csv")
@Tag(name = "CSV Import", description = "API für den Import von Schüler- und Lehrerdaten via CSV")
@SecurityRequirement(name = "bearerAuth")
public class CSVImportController {

    @Autowired
    private CSVImportService csvImportService;

    @Operation(summary = "Schüler importieren", description = "Importiert Schülerdaten aus einer CSV-Datei")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Import erfolgreich", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert"),
            @ApiResponse(responseCode = "500", description = "Fehler beim Import")
    })
    @PostMapping("/students/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> studentsImport(
            @Parameter(description = "CSV-Datei mit Schülerdaten") @RequestParam("file") MultipartFile file,
            @Parameter(description = "Mapping der CSV-Spalten zu Datenbankfeldern") @RequestParam Map<String, String> columnMapping) {

        try {
            ImportResult result = csvImportService.importCSV(file, columnMapping, RoleType.STUDENTS);
            Map<String, Object> response = new HashMap<>();
            response.put("successful", true);
            response.put("successCount", result.getSuccessCount());
            response.put("failureCount", result.getFailureCount());
            response.put("errors", result.getErrors());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("successful", false);
            response.put("message", "Fehler beim Import: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @Operation(summary = "Lehrer importieren", description = "Importiert Lehrerdaten aus einer CSV-Datei")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Import erfolgreich", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert"),
            @ApiResponse(responseCode = "500", description = "Fehler beim Import")
    })
    @PostMapping("/teacher/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> teacherImport(
            @Parameter(description = "CSV-Datei mit Lehrerdaten") @RequestParam("file") MultipartFile file,
            @Parameter(description = "Mapping der CSV-Spalten zu Datenbankfeldern") @RequestParam Map<String, String> columnMapping) {

        try {
            ImportResult result = csvImportService.importCSV(file, columnMapping, RoleType.TEACHER);
            Map<String, Object> response = new HashMap<>();
            response.put("successful", true);
            response.put("successCount", result.getSuccessCount());
            response.put("failureCount", result.getFailureCount());
            response.put("errors", result.getErrors());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("successful", false);
            response.put("message", "Fehler beim Import: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}