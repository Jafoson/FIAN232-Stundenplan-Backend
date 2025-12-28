package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Room-Klasse und ihre Funktionalitäten.
 */
public class RoomTest {

    private Room room;
    private Lesson lesson;

    @BeforeEach
    void setUp() {
        room = new Room();
        lesson = new Lesson();
    }

    /**
     * Testet die Grundfunktionen eines Raums (Setter und Getter).
     */
    @Test
    void testBasicRoomFunctions() {
        // Testdaten
        Long id = 1L;
        String location = "A101";

        // Setzen der Werte
        room.setId(id);
        room.setLocation(location);

        // Überprüfung der Werte
        assertEquals(id, room.getId());
        assertEquals(location, room.getLocation());
    }

    /**
     * Testet die Unterrichtsstunden-Beziehung eines Raums.
     */
    @Test
    void testRoomLessonRelation() {
        // Unterrichtsstunde vorbereiten
        lesson.setName("Mathematik");
        lesson.setStartzeit(LocalDateTime.now());
        lesson.setEndzeit(LocalDateTime.now().plusHours(2));
        List<Lesson> lessons = new ArrayList<>();
        lessons.add(lesson);

        // Unterrichtsstunden setzen und überprüfen
        room.setLessons(lessons);
        assertEquals(1, room.getLessons().size());
        assertEquals("Mathematik", room.getLessons().get(0).getName());
    }

    /**
     * Testet das Hinzufügen mehrerer Unterrichtsstunden zu einem Raum.
     */
    @Test
    void testMultipleLessonsInRoom() {
        // Mehrere Unterrichtsstunden vorbereiten
        Lesson lesson1 = new Lesson();
        lesson1.setName("Mathematik");
        Lesson lesson2 = new Lesson();
        lesson2.setName("Physik");

        List<Lesson> lessons = new ArrayList<>();
        lessons.add(lesson1);
        lessons.add(lesson2);

        // Unterrichtsstunden setzen und überprüfen
        room.setLessons(lessons);
        assertEquals(2, room.getLessons().size());
        assertTrue(room.getLessons().stream()
                .anyMatch(l -> l.getName().equals("Mathematik")));
        assertTrue(room.getLessons().stream()
                .anyMatch(l -> l.getName().equals("Physik")));
    }

    /**
     * Testet einen Raum ohne Unterrichtsstunden.
     */
    @Test
    void testRoomWithoutLessons() {
        // Überprüfen, dass die Unterrichtsstundenliste initial null ist
        assertNull(room.getLessons());

        // Leere Liste setzen
        room.setLessons(new ArrayList<>());
        assertTrue(room.getLessons().isEmpty());
    }

    /**
     * Testet die Validierung der Raum-Location.
     */
    @Test
    void testRoomLocationValidation() {
        // Test mit leerem Location-String
        room.setLocation("");
        assertEquals("", room.getLocation());

        // Test mit null Location
        room.setLocation(null);
        assertNull(room.getLocation());
    }
}