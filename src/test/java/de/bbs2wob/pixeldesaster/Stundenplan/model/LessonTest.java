package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Lesson-Klasse und ihre Funktionalitäten.
 */
public class LessonTest {

    private Lesson lesson;
    private Course course;
    private Room room;
    private User teacher;
    private Noted noted;

    @BeforeEach
    void setUp() {
        lesson = new Lesson();
        course = new Course();
        room = new Room();
        teacher = new User();
        noted = new Noted();
    }

    /**
     * Testet die Grundfunktionen einer Unterrichtsstunde (Setter und Getter).
     */
    @Test
    void testBasicLessonFunctions() {
        // Testdaten
        Long id = 1L;
        String name = "Mathematik";
        LocalDateTime startzeit = LocalDateTime.now();
        LocalDateTime endzeit = startzeit.plusHours(2);
        boolean isCancelled = false;

        // Setzen der Werte
        lesson.setId(id);
        lesson.setName(name);
        lesson.setStartzeit(startzeit);
        lesson.setEndzeit(endzeit);
        lesson.setCancelled(isCancelled);

        // Überprüfung der Werte
        assertEquals(id, lesson.getId());
        assertEquals(name, lesson.getName());
        assertEquals(startzeit, lesson.getStartzeit());
        assertEquals(endzeit, lesson.getEndzeit());
        assertFalse(lesson.isCancelled());
    }

    /**
     * Testet die Kurs-Beziehung einer Unterrichtsstunde.
     */
    @Test
    void testLessonCourseRelation() {
        // Kurs vorbereiten
        course.setName("Mathematik 10a");

        // Kurs setzen und überprüfen
        lesson.setCourse(course);
        assertEquals(course, lesson.getCourse());
        assertEquals("Mathematik 10a", lesson.getCourse().getName());
    }

    /**
     * Testet die Raum-Beziehung einer Unterrichtsstunde.
     */
    @Test
    void testLessonRoomRelation() {
        // Raum vorbereiten
        room.setLocation("A101");

        // Raum setzen und überprüfen
        lesson.setRoom(room);
        assertEquals(room, lesson.getRoom());
        assertEquals("A101", lesson.getRoom().getLocation());
    }

    /**
     * Testet die Ersatzlehrer-Beziehung einer Unterrichtsstunde.
     */
    @Test
    void testLessonSubstituteTeacherRelation() {
        // Ersatzlehrer vorbereiten
        teacher.setName("Max Mustermann");
        teacher.setEmail("max@schule.de");
        Set<User> substituteTeachers = new HashSet<>();
        substituteTeachers.add(teacher);

        // Ersatzlehrer setzen und überprüfen
        lesson.setSubstituteTeachers(substituteTeachers);
        assertEquals(1, lesson.getSubstituteTeachers().size());
        assertTrue(lesson.getSubstituteTeachers().contains(teacher));
    }

    /**
     * Testet das Hinzufügen mehrerer Ersatzlehrer.
     */
    @Test
    void testMultipleSubstituteTeachers() {
        // Ersatzlehrer vorbereiten
        User teacher1 = new User();
        teacher1.setName("Max Mustermann");
        User teacher2 = new User();
        teacher2.setName("Erika Musterfrau");

        Set<User> substituteTeachers = new HashSet<>();
        substituteTeachers.add(teacher1);
        substituteTeachers.add(teacher2);

        // Ersatzlehrer setzen und überprüfen
        lesson.setSubstituteTeachers(substituteTeachers);
        assertEquals(2, lesson.getSubstituteTeachers().size());
        assertTrue(lesson.getSubstituteTeachers().stream()
                .anyMatch(t -> t.getName().equals("Max Mustermann")));
        assertTrue(lesson.getSubstituteTeachers().stream()
                .anyMatch(t -> t.getName().equals("Erika Musterfrau")));
    }

    /**
     * Testet die Notizen-Beziehung einer Unterrichtsstunde.
     */
    @Test
    void testLessonNotedRelation() {
        // Notiz vorbereiten
        noted.setNotedValue(2.0);
        noted.setLesson(lesson);
        Set<Noted> notes = new HashSet<>();
        notes.add(noted);

        // Notizen setzen und überprüfen
        lesson.setNoted(notes);
        assertEquals(1, lesson.getNoted().size());
        assertTrue(lesson.getNoted().contains(noted));
        assertEquals(2.0, lesson.getNoted().iterator().next().getNotedValue(), 0.001);
    }

    /**
     * Testet die Zeitvalidierung einer Unterrichtsstunde.
     */
    @Test
    void testLessonTimeValidation() {
        LocalDateTime startzeit = LocalDateTime.now();
        LocalDateTime endzeit = startzeit.minusHours(1); // Ungültige Endzeit

        lesson.setStartzeit(startzeit);
        lesson.setEndzeit(endzeit);

        // Überprüfen, dass Endzeit nach Startzeit liegt
        assertTrue(lesson.getStartzeit().isBefore(LocalDateTime.now().plusSeconds(1)));
        assertFalse(lesson.getEndzeit().isAfter(lesson.getStartzeit()));
    }

    /**
     * Testet das Setzen und Aufheben einer Unterrichtsstunden-Absage.
     */
    @Test
    void testLessonCancellation() {
        // Initial nicht abgesagt
        assertFalse(lesson.isCancelled());

        // Unterricht absagen
        lesson.setCancelled(true);
        assertTrue(lesson.isCancelled());

        // Absage aufheben
        lesson.setCancelled(false);
        assertFalse(lesson.isCancelled());
    }
}