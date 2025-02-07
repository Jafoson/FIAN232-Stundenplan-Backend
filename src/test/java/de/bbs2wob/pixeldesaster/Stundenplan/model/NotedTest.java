package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Noted-Klasse und ihre Funktionalitäten.
 */
public class NotedTest {

    private Noted noted;
    private Lesson lesson;

    @BeforeEach
    void setUp() {
        noted = new Noted();
        lesson = new Lesson();
    }

    /**
     * Testet die Grundfunktionen einer Notiz (Setter und Getter).
     */
    @Test
    void testBasicNotedFunctions() {
        // Testdaten
        Long id = 1L;
        double notedValue = 2.0;

        // Setzen der Werte
        noted.setId(id);
        noted.setNotedValue(notedValue);

        // Überprüfung der Werte
        assertEquals(id, noted.getId());
        assertEquals(notedValue, noted.getNotedValue(), 0.001);
    }

    /**
     * Testet die Unterrichtsstunden-Beziehung einer Notiz.
     */
    @Test
    void testNotedLessonRelation() {
        // Unterrichtsstunde vorbereiten
        lesson.setName("Mathematik");

        // Unterrichtsstunde setzen und überprüfen
        noted.setLesson(lesson);
        assertEquals(lesson, noted.getLesson());
        assertEquals("Mathematik", noted.getLesson().getName());
    }

    /**
     * Testet die Validierung der Notenwerte.
     */
    @Test
    void testNotedValueValidation() {
        // Test mit verschiedenen Notenwerten
        double[] testValues = { 1.0, 1.3, 2.0, 2.3, 3.0, 3.3, 4.0, 4.3, 5.0, 6.0 };

        for (double value : testValues) {
            noted.setNotedValue(value);
            assertEquals(value, noted.getNotedValue(), 0.001);
        }
    }

    /**
     * Testet extreme Notenwerte.
     */
    @Test
    void testExtremeNotedValues() {
        // Test mit 0.0
        noted.setNotedValue(0.0);
        assertEquals(0.0, noted.getNotedValue(), 0.001);

        // Test mit sehr großem Wert
        noted.setNotedValue(Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, noted.getNotedValue(), 0.001);

        // Test mit negativem Wert
        noted.setNotedValue(-1.0);
        assertEquals(-1.0, noted.getNotedValue(), 0.001);
    }

    /**
     * Testet die Notiz ohne zugewiesene Unterrichtsstunde.
     */
    @Test
    void testNotedWithoutLesson() {
        assertNull(noted.getLesson());
    }
}