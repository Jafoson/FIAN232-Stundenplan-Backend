package de.bbs2wob.pixeldesaster.Stundenplan.model;

import jakarta.persistence.*;

@Entity
@Table(name = "noted")
public class Noted {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double notedValue;

    @ManyToOne
    @JoinColumn(name = "lesson_id")
    private Lesson lesson;

    // 🔹 Konstruktoren
    public Noted() {}

    // 🔹 Getter & Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getNotedValue() {
        return notedValue;
    }

    public void setNotedValue(double notedValue) {
        this.notedValue = notedValue;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }
}