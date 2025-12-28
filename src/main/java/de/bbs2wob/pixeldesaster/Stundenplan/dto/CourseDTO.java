package de.bbs2wob.pixeldesaster.Stundenplan.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO für Kursinformationen")
public class CourseDTO {

    @Schema(description = "Eindeutige ID des Kurses")
    private Long id;

    @Schema(description = "Name des Kurses")
    private String name;

    public CourseDTO() {
    }

    public CourseDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}