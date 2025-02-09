package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import de.bbs2wob.pixeldesaster.Stundenplan.model.Lesson;
import de.bbs2wob.pixeldesaster.Stundenplan.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/schedule/lessons")
@Tag(name = "Unterrichtsstunden", description = "API für die Verwaltung von Unterrichtsstunden")
@SecurityRequirement(name = "bearerAuth")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @Operation(summary = "Alle Unterrichtsstunden abrufen", description = "Gibt eine Liste aller Unterrichtsstunden zurück")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Unterrichtsstunden erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Lesson.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/get/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Lesson>> getAllLessons() {
        List<Lesson> lessons = lessonService.getAllLessons();
        return ResponseEntity.ok(lessons);
    }

    @Operation(summary = "Zugewiesene Unterrichtsstunden abrufen", description = "Gibt eine Liste der Unterrichtsstunden zurück, die dem eingeloggten Lehrer zugewiesen sind")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Unterrichtsstunden erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Lesson.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/get/assigned")
    @PreAuthorize("hasAnyRole('TEACHER', 'STUDENTS')")
    public ResponseEntity<List<Lesson>> getAssignedLessons() {
        List<Lesson> lessons = lessonService.getAssignedLessons();
        return ResponseEntity.ok(lessons);
    }

    @Operation(summary = "Unterrichtsstunde erstellen", description = "Erstellt eine neue Unterrichtsstunde")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Unterrichtsstunde erfolgreich erstellt", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Lesson.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN') or @lessonSecurityService.isTeacherInCourse(#lesson.course.id)")
    public ResponseEntity<Lesson> createLesson(@RequestBody Lesson lesson) {
        Lesson createdLesson = lessonService.createLesson(lesson);
        return ResponseEntity.ok(createdLesson);
    }

    @Operation(summary = "Unterrichtsstunde aktualisieren", description = "Aktualisiert eine bestehende Unterrichtsstunde")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Unterrichtsstunde erfolgreich aktualisiert", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Lesson.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN') or @lessonSecurityService.isTeacherInLesson(#id)")
    public ResponseEntity<Lesson> updateLesson(@PathVariable Long id, @RequestBody Lesson lesson) {
        Lesson updatedLesson = lessonService.updateLesson(id, lesson);
        return ResponseEntity.ok(updatedLesson);
    }

    @Operation(summary = "Unterrichtsstunde löschen", description = "Löscht eine bestehende Unterrichtsstunde")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Unterrichtsstunde erfolgreich gelöscht"),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN') or @lessonSecurityService.isTeacherInLesson(#id)")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Unterrichtsstunde absagen", description = "Sagt eine bestehende Unterrichtsstunde ab")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Unterrichtsstunde erfolgreich abgesagt", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Lesson.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasRole('ADMIN') or @lessonSecurityService.isTeacherInLesson(#id)")
    public ResponseEntity<Lesson> cancelLesson(@PathVariable Long id) {
        Lesson cancelledLesson = lessonService.cancelLesson(id);
        return ResponseEntity.ok(cancelledLesson);
    }
}