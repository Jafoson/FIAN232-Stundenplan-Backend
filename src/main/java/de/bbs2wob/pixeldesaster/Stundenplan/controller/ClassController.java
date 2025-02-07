package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.bbs2wob.pixeldesaster.Stundenplan.model.ClassEntity;
import de.bbs2wob.pixeldesaster.Stundenplan.service.ClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/schedule/classes")
@Tag(name = "Klassen", description = "API für die Verwaltung von Schulklassen")
@SecurityRequirement(name = "bearerAuth")
public class ClassController {

    @Autowired
    private ClassService classService;

    @Operation(summary = "Alle Klassen abrufen", description = "Gibt eine Liste aller Schulklassen zurück")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Klassen erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClassEntity.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClassEntity>> getAllClasses() {
        List<ClassEntity> classes = classService.getAllClasses();
        return ResponseEntity.ok(classes);
    }

}