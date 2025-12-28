package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import de.bbs2wob.pixeldesaster.Stundenplan.dto.CourseDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Course;
import de.bbs2wob.pixeldesaster.Stundenplan.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/schedule/courses")
@Tag(name = "Kurse", description = "API für die Verwaltung von Kursen")
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Operation(summary = "Alle Kurse abrufen", description = "Gibt eine Liste aller Kurse zurück")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Kurse erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CourseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/get/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<List<CourseDTO>> getAllCourses() {
        List<CourseDTO> courses = courseService.getAllCourses().stream()
                .map(course -> new CourseDTO(course.getId(), course.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    @Operation(summary = "Zugewiesene Kurse abrufen", description = "Gibt eine Liste der Kurse zurück, auf die der aktuelle Benutzer zugreifen kann")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Kurse erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CourseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/get/assigned")
    @PreAuthorize("hasAnyRole('STUDENTS', 'TEACHER')")
    public ResponseEntity<List<CourseDTO>> getAssignedCourses() {
        List<CourseDTO> courses = courseService.getAssignedCourses().stream()
                .map(course -> new CourseDTO(course.getId(), course.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    @Operation(summary = "Kurs erstellen", description = "Erstellt einen neuen Kurs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Kurs erfolgreich erstellt", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Course.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        Course createdCourse = courseService.createCourse(course);
        return ResponseEntity.ok(createdCourse);
    }

    @Operation(summary = "Kurs aktualisieren", description = "Aktualisiert einen bestehenden Kurs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Kurs erfolgreich aktualisiert", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Course.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        Course updatedCourse = courseService.updateCourse(id, course);
        return ResponseEntity.ok(updatedCourse);
    }

    @Operation(summary = "Kurs löschen", description = "Löscht einen bestehenden Kurs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Kurs erfolgreich gelöscht"),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Kurse nach IDs abrufen", description = "Gibt eine Liste von Kursen zurück, die den angegebenen IDs entsprechen")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Kurse erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CourseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/get/by-ids")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENTS')")
    public ResponseEntity<List<CourseDTO>> getCoursesByIds(@RequestParam("ids") Long[] ids) {
        List<CourseDTO> courses = courseService.getCoursesByIds(List.of(ids)).stream()
                .map(course -> new CourseDTO(course.getId(), course.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }
}
