package de.bbs2wob.pixeldesaster.Stundenplan.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "lessons")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalDateTime startzeit;
    private LocalDateTime endzeit;
    private boolean isCancelled;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    @JsonBackReference
    private Course course;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    @JsonManagedReference
    private Room room;

    @ManyToMany
    @JoinTable(name = "lesson_substitute_teachers", joinColumns = @JoinColumn(name = "lesson_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    @JsonManagedReference
    private Set<User> substituteTeachers;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Noted> noted;

    // 🔹 Konstruktoren
    public Lesson() {
    }

    // 🔹 Getter & Setter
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

    public LocalDateTime getStartzeit() {
        return startzeit;
    }

    public void setStartzeit(LocalDateTime startzeit) {
        this.startzeit = startzeit;
    }

    public LocalDateTime getEndzeit() {
        return endzeit;
    }

    public void setEndzeit(LocalDateTime endzeit) {
        this.endzeit = endzeit;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Set<User> getSubstituteTeachers() {
        return substituteTeachers;
    }

    public void setSubstituteTeachers(Set<User> substituteTeachers) {
        this.substituteTeachers = substituteTeachers;
    }

    public Set<Noted> getNoted() {
        return noted;
    }

    public void setNoted(Set<Noted> noted) {
        this.noted = noted;
    }

    public boolean isCancelled() {
        return isCancelled;
    }

    public void setCancelled(boolean isCancelled) {
        this.isCancelled = isCancelled;
    }
}