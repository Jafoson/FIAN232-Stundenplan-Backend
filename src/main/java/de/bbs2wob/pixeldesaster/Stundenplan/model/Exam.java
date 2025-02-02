package de.bbs2wob.pixeldesaster.Stundenplan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "exams")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double noted;
    private LocalDateTime zeitraum;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToMany
    @JoinTable(
            name = "exam_substitute_teachers",
            joinColumns = @JoinColumn(name = "exam_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> ersatzLehrer;

    // 🔹 Konstruktoren
    public Exam() {}

    // 🔹 Getter & Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getNoted() {
        return noted;
    }

    public void setNoted(double noted) {
        this.noted = noted;
    }

    public LocalDateTime getZeitraum() {
        return zeitraum;
    }

    public void setZeitraum(LocalDateTime zeitraum) {
        this.zeitraum = zeitraum;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Set<User> getErsatzLehrer() {
        return ersatzLehrer;
    }

    public void setErsatzLehrer(Set<User> ersatzLehrer) {
        this.ersatzLehrer = ersatzLehrer;
    }
}