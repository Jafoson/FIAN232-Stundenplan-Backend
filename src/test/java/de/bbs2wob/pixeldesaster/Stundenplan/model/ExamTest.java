package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Exam-Klasse und ihre Funktionalitäten.
 */
public class ExamTest {

    private Exam exam;
    private Course course;
    private User teacher;

    @BeforeEach
    void setUp() {
        exam = new Exam();
        course = new Course();
        teacher = new User();
    }

    /**
     * Testet die Grundfunktionen einer Prüfung (Setter und Getter).
     */
    @Test
    void testBasicExamFunctions() {
        // Testdaten
        Long id = 1L;
        double noted = 2.0;
        LocalDateTime zeitraum = LocalDateTime.now().plusDays(7);

        // Setzen der Werte
        exam.setId(id);
        exam.setNoted(noted);
        exam.setZeitraum(zeitraum);

        // Überprüfung der Werte
        assertEquals(id, exam.getId());
        assertEquals(noted, exam.getNoted(), 0.001);
        assertEquals(zeitraum, exam.getZeitraum());
    }

    /**
     * Testet die Kurs-Beziehung einer Prüfung.
     */
    @Test
    void testExamCourseRelation() {
        // Kurs vorbereiten
        course.setName("Mathematik 10a");

        // Kurs setzen und überprüfen
        exam.setCourse(course);
        assertEquals(course, exam.getCourse());
        assertEquals("Mathematik 10a", exam.getCourse().getName());
    }

    /**
     * Testet die Ersatzlehrer-Beziehung einer Prüfung.
     */
    @Test
    void testExamSubstituteTeacherRelation() {
        // Ersatzlehrer vorbereiten
        teacher.setName("Max Mustermann");
        teacher.setEmail("max@schule.de");
        Set<User> ersatzLehrer = new HashSet<>();
        ersatzLehrer.add(teacher);

        // Ersatzlehrer setzen und überprüfen
        exam.setErsatzLehrer(ersatzLehrer);
        assertEquals(1, exam.getErsatzLehrer().size());
        assertTrue(exam.getErsatzLehrer().contains(teacher));
        assertEquals("Max Mustermann", exam.getErsatzLehrer().iterator().next().getName());
    }

    /**
     * Testet das Hinzufügen mehrerer Ersatzlehrer zu einer Prüfung.
     */
    @Test
    void testMultipleSubstituteTeachers() {
        // Ersatzlehrer vorbereiten
        User teacher1 = new User();
        teacher1.setName("Max Mustermann");
        User teacher2 = new User();
        teacher2.setName("Erika Musterfrau");

        Set<User> ersatzLehrer = new HashSet<>();
        ersatzLehrer.add(teacher1);
        ersatzLehrer.add(teacher2);

        // Ersatzlehrer setzen und überprüfen
        exam.setErsatzLehrer(ersatzLehrer);
        assertEquals(2, exam.getErsatzLehrer().size());
        assertTrue(exam.getErsatzLehrer().stream()
                .anyMatch(t -> t.getName().equals("Max Mustermann")));
        assertTrue(exam.getErsatzLehrer().stream()
                .anyMatch(t -> t.getName().equals("Erika Musterfrau")));
    }

    /**
     * Testet die Validierung der Notenwerte.
     */
    @Test
    void testExamNotedValidation() {
        // Test mit verschiedenen Notenwerten
        double[] testValues = { 1.0, 1.3, 2.0, 2.3, 3.0, 3.3, 4.0, 4.3, 5.0, 6.0 };

        for (double value : testValues) {
            exam.setNoted(value);
            assertEquals(value, exam.getNoted(), 0.001);
        }
    }

    /**
     * Testet extreme Notenwerte.
     */
    @Test
    void testExtremeNotedValues() {
        // Test mit 0.0
        exam.setNoted(0.0);
        assertEquals(0.0, exam.getNoted(), 0.001);

        // Test mit sehr großem Wert
        exam.setNoted(Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, exam.getNoted(), 0.001);

        // Test mit negativem Wert
        exam.setNoted(-1.0);
        assertEquals(-1.0, exam.getNoted(), 0.001);
    }

    /**
     * Testet die Zeitraum-Validierung einer Prüfung.
     */
    @Test
    void testExamZeitraumValidation() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(7);
        LocalDateTime past = now.minusDays(7);

        // Test mit zukünftigem Zeitraum
        exam.setZeitraum(future);
        assertTrue(exam.getZeitraum().isAfter(now));

        // Test mit vergangenem Zeitraum
        exam.setZeitraum(past);
        assertTrue(exam.getZeitraum().isBefore(now));
    }
}