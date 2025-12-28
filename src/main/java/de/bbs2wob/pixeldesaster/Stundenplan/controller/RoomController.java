package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import de.bbs2wob.pixeldesaster.Stundenplan.dto.RoomDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Room;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoomRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Räume", description = "API für die Verwaltung von Räumen")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @Operation(summary = "Alle Räume abrufen", description = "Gibt eine Liste aller Räume mit ID und Name zurück")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste der Räume erfolgreich abgerufen", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RoomDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert")
    })
    @GetMapping("/get/all")
    public ResponseEntity<List<RoomDTO>> getAllRooms() {
        List<RoomDTO> rooms = roomRepository.findAll().stream()
                .map(room -> {
                    RoomDTO dto = new RoomDTO();
                    dto.setId(room.getId());
                    dto.setLocation(room.getLocation());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(rooms);
    }

    @Operation(summary = "Raum nach ID abrufen", description = "Gibt einen Raum anhand seiner ID zurück")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Raum erfolgreich gefunden", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RoomDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nicht authentifiziert"),
            @ApiResponse(responseCode = "403", description = "Nicht autorisiert"),
            @ApiResponse(responseCode = "404", description = "Raum nicht gefunden")
    })
    @GetMapping("/get/{id}")
    public ResponseEntity<RoomDTO> getRoomById(@PathVariable Long id) {
        return roomRepository.findById(id)
                .map(room -> {
                    RoomDTO dto = new RoomDTO();
                    dto.setId(room.getId());
                    dto.setLocation(room.getLocation());
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}