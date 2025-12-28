package de.bbs2wob.pixeldesaster.Stundenplan.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO für die Aktualisierung von Unterrichtsstunden")
public class LessonUpdateDTO {

    @Schema(description = "Name der Unterrichtsstunde")
    private String name;

    @Schema(description = "Startzeit der Unterrichtsstunde")
    private String startTime;

    @Schema(description = "Endzeit der Unterrichtsstunde")
    private String endTime;

    @Schema(description = "ID des Vertretungslehrers")
    private Long substituteTeacherId;

    @Schema(description = "ID des Raums")
    private Long roomId;

    public LessonUpdateDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Long getSubstituteTeacherId() {
        return substituteTeacherId;
    }

    public void setSubstituteTeacherId(Long substituteTeacherId) {
        this.substituteTeacherId = substituteTeacherId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }
}