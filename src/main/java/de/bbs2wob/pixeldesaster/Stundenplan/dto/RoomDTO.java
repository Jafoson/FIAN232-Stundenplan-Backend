package de.bbs2wob.pixeldesaster.Stundenplan.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class RoomDTO {
    @Schema(description = "Die eindeutige ID des Raums")
    private Long id;

    @Schema(description = "Der Name/Standort des Raums")
    private String location;

    // Getter und Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}