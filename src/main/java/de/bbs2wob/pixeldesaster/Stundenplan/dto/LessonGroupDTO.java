package de.bbs2wob.pixeldesaster.Stundenplan.dto;

import java.time.LocalDate;
import java.util.List;

public class LessonGroupDTO {
    private LocalDate date;
    private List<LessonDTO> data;

    public LessonGroupDTO() {
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<LessonDTO> getData() {
        return data;
    }

    public void setData(List<LessonDTO> data) {
        this.data = data;
    }
}