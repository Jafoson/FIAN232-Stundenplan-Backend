package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.result.ImportResult;
import de.bbs2wob.pixeldesaster.Stundenplan.service.CSVImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/csv")
public class CSVImportController {

    @Autowired
    private CSVImportService csvImportService;


    @PostMapping("/students/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> studentsImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam Map<String, String> columnMapping) {

        try {
            ImportResult result = csvImportService.importCSV(file, columnMapping, RoleType.STUDENTS);
            return ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Fehler beim Import: " + e.getMessage());
        }
    }

    @PostMapping("/teacher/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> teacherImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam Map<String, String> columnMapping) {

        try {
            ImportResult result = csvImportService.importCSV(file, columnMapping, RoleType.TEACHER);
            return ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Fehler beim Import: " + e.getMessage());
        }
    }
}