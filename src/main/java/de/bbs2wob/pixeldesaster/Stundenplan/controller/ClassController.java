package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.bbs2wob.pixeldesaster.Stundenplan.model.ClassEntity;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.ClassRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.service.ClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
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
    @GetMapping("/get/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClassEntity>> getAllClasses() {
        List<ClassEntity> classes = classService.getAllClasses();
        return ResponseEntity.ok(classes);
    }

    @Operation(summary = "Eingeteilte Klassen abrufen", description = "Gibt eine Liste der Klassen zurück, auf die der aktuelle Benutzer zugreifen kann")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Klassen erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClassEntity.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/get/divided")
    @PreAuthorize("hasAnyRole('STUDENTS', 'TEACHER')")
    public ResponseEntity<List<ClassEntity>> getDividedClasses() {
        List<ClassEntity> classes = classService.getDividedClasses();
        return ResponseEntity.ok(classes);
    }

    @Operation(summary = "Klasse erstellen", description = "Erstellt eine neue Schulklasse")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Klasse erfolgreich erstellt", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClassEntity.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClassEntity> createClass(@RequestBody ClassEntity classEntity) {
        ClassEntity createdClass = classService.createClass(classEntity);
        return ResponseEntity.ok(createdClass);
    }

    @Operation(summary = "Klasse aktualisieren", description = "Aktualisiert eine bestehende Schulklasse")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Klasse erfolgreich aktualisiert", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClassEntity.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClassEntity> updateClass(@PathVariable Long id, @RequestBody ClassRequest classRequest) {
        ClassEntity updatedClass = classService.updateClass(id, classRequest);
        return ResponseEntity.ok(updatedClass);
    }

    @Operation(summary = "Klasse löschen", description = "Löscht eine bestehende Schulklasse")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Klasse erfolgreich gelöscht"),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteClass(@PathVariable Long id) {
        classService.deleteClass(id);
        return ResponseEntity.ok().build();
    }

}