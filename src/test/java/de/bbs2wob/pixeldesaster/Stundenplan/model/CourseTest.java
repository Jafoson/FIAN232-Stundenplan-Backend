package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Course-Klasse und ihre Funktionalitäten.
 */
public class CourseTest {

    private Course course;
    private User teacher;
    private User student;
    private Lesson lesson;
    private Exam exam;

    @BeforeEach
    void setUp() {
        course = new Course();
        teacher = new User();
        student = new User();
        lesson = new Lesson();
        exam = new Exam();
    }

    /**
     * Testet die Grundfunktionen eines Kurses (Setter und Getter).
     */
    @Test
    void testBasicCourseFunctions() {
        // Testdaten
        Long id = 1L;
        String name = "Mathematik 10a";

        // Setzen der Werte
        course.setId(id);
        course.setName(name);

        // Überprüfung der Werte
        assertEquals(id, course.getId());
        assertEquals(name, course.getName());
    }

    /**
     * Testet die Lehrer-Beziehung eines Kurses.
     */
    @Test
    void testCourseTeacherRelation() {
        // Lehrer vorbereiten
        teacher.setName("Max Mustermann");
        teacher.setEmail("max@schule.de");
        Set<User> teachers = new HashSet<>();
        teachers.add(teacher);

        // Lehrer setzen und überprüfen
        course.setTeachers(teachers);
        assertEquals(1, course.getTeachers().size());
        assertTrue(course.getTeachers().contains(teacher));
        assertEquals("Max Mustermann", course.getTeachers().iterator().next().getName());
    }

    /**
     * Testet die Schüler-Beziehung eines Kurses.
     */
    @Test
    void testCourseStudentRelation() {
        // Schüler vorbereiten
        student.setName("Erika Musterfrau");
        student.setEmail("erika@schule.de");
        Set<User> students = new HashSet<>();
        students.add(student);

        // Schüler setzen und überprüfen
        course.setStudents(students);
        assertEquals(1, course.getStudents().size());
        assertTrue(course.getStudents().contains(student));
        assertEquals("Erika Musterfrau", course.getStudents().iterator().next().getName());
    }

    /**
     * Testet die Unterrichtsstunden-Beziehung eines Kurses.
     */
    @Test
    void testCourseLessonRelation() {
        // Unterrichtsstunde vorbereiten
        lesson.setName("Mathematik");
        lesson.setStartzeit(LocalDateTime.now());
        lesson.setEndzeit(LocalDateTime.now().plusHours(2));
        Set<Lesson> lessons = new HashSet<>();
        lessons.add(lesson);

        // Unterrichtsstunden setzen und überprüfen
        course.setLessons(lessons);
        assertEquals(1, course.getLessons().size());
        assertTrue(course.getLessons().contains(lesson));
        assertEquals("Mathematik", course.getLessons().iterator().next().getName());
    }

    /**
     * Testet die Prüfungs-Beziehung eines Kurses.
     */
    @Test
    void testCourseExamRelation() {
        // Prüfung vorbereiten
        exam.setNoted(2.0);
        exam.setZeitraum(LocalDateTime.now().plusDays(7));
        Set<Exam> exams = new HashSet<>();
        exams.add(exam);

        // Prüfungen setzen und überprüfen
        course.setExams(exams);
        assertEquals(1, course.getExams().size());
        assertTrue(course.getExams().contains(exam));
        assertEquals(2.0, course.getExams().iterator().next().getNoted(), 0.001);
    }

    /**
     * Testet das Hinzufügen mehrerer Lehrer zu einem Kurs.
     */
    @Test
    void testMultipleTeachersInCourse() {
        // Lehrer vorbereiten
        User teacher1 = new User();
        teacher1.setName("Max Mustermann");
        User teacher2 = new User();
        teacher2.setName("John Doe");

        Set<User> teachers = new HashSet<>();
        teachers.add(teacher1);
        teachers.add(teacher2);

        // Lehrer setzen und überprüfen
        course.setTeachers(teachers);
        assertEquals(2, course.getTeachers().size());
        assertTrue(course.getTeachers().stream()
                .anyMatch(t -> t.getName().equals("Max Mustermann")));
        assertTrue(course.getTeachers().stream()
                .anyMatch(t -> t.getName().equals("John Doe")));
    }

    /**
     * Testet das Hinzufügen mehrerer Schüler zu einem Kurs.
     */
    @Test
    void testMultipleStudentsInCourse() {
        // Schüler vorbereiten
        User student1 = new User();
        student1.setName("Erika Musterfrau");
        User student2 = new User();
        student2.setName("Jane Doe");

        Set<User> students = new HashSet<>();
        students.add(student1);
        students.add(student2);

        // Schüler setzen und überprüfen
        course.setStudents(students);
        assertEquals(2, course.getStudents().size());
        assertTrue(course.getStudents().stream()
                .anyMatch(s -> s.getName().equals("Erika Musterfrau")));
        assertTrue(course.getStudents().stream()
                .anyMatch(s -> s.getName().equals("Jane Doe")));
    }

    /**
     * Testet einen Kurs ohne zugewiesene Beziehungen.
     */
    @Test
    void testEmptyCourse() {
        // Überprüfen, dass alle Listen initial leer sind
        assertNotNull(course.getTeachers());
        assertNotNull(course.getStudents());
        assertNotNull(course.getLessons());
        assertNotNull(course.getExams());

        assertTrue(course.getTeachers().isEmpty());
        assertTrue(course.getStudents().isEmpty());
        assertTrue(course.getLessons().isEmpty());
        assertTrue(course.getExams().isEmpty());
    }
}