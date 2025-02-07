package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die ClassEntity-Klasse und ihre Funktionalitäten.
 */
public class ClassEntityTest {

    private ClassEntity classEntity;
    private User teacher;
    private User student;
    private Course course;

    @BeforeEach
    void setUp() {
        classEntity = new ClassEntity();
        teacher = new User();
        student = new User();
        course = new Course();
    }

    /**
     * Testet die Grundfunktionen einer Klasse (Setter und Getter).
     */
    @Test
    void testBasicClassFunctions() {
        // Testdaten
        Long id = 1L;
        String name = "10a";

        // Setzen der Werte
        classEntity.setId(id);
        classEntity.setName(name);

        // Überprüfung der Werte
        assertEquals(id, classEntity.getId());
        assertEquals(name, classEntity.getName());
    }

    /**
     * Testet die Lehrer-Beziehung einer Klasse.
     */
    @Test
    void testClassTeacherRelation() {
        // Lehrer vorbereiten
        teacher.setName("Max Mustermann");
        teacher.setEmail("max@schule.de");
        Set<User> teachers = new HashSet<>();
        teachers.add(teacher);

        // Lehrer setzen und überprüfen
        classEntity.setTeachers(teachers);
        assertEquals(1, classEntity.getTeachers().size());
        assertTrue(classEntity.getTeachers().contains(teacher));
        assertEquals("Max Mustermann", classEntity.getTeachers().iterator().next().getName());
    }

    /**
     * Testet die Schüler-Beziehung einer Klasse.
     */
    @Test
    void testClassStudentRelation() {
        // Schüler vorbereiten
        student.setName("Erika Musterfrau");
        student.setEmail("erika@schule.de");
        Set<User> students = new HashSet<>();
        students.add(student);

        // Schüler setzen und überprüfen
        classEntity.setStudents(students);
        assertEquals(1, classEntity.getStudents().size());
        assertTrue(classEntity.getStudents().contains(student));
        assertEquals("Erika Musterfrau", classEntity.getStudents().iterator().next().getName());
    }

    /**
     * Testet die Kurs-Beziehung einer Klasse.
     */
    @Test
    void testClassCourseRelation() {
        // Kurs vorbereiten
        course.setName("Mathematik");
        Set<Course> courses = new HashSet<>();
        courses.add(course);

        // Kurse setzen und überprüfen
        classEntity.setCourses(courses);
        assertEquals(1, classEntity.getCourses().size());
        assertTrue(classEntity.getCourses().contains(course));
        assertEquals("Mathematik", classEntity.getCourses().iterator().next().getName());
    }

    /**
     * Testet das Hinzufügen mehrerer Lehrer zu einer Klasse.
     */
    @Test
    void testMultipleTeachersInClass() {
        // Lehrer vorbereiten
        User teacher1 = new User();
        teacher1.setName("Max Mustermann");
        User teacher2 = new User();
        teacher2.setName("John Doe");

        Set<User> teachers = new HashSet<>();
        teachers.add(teacher1);
        teachers.add(teacher2);

        // Lehrer setzen und überprüfen
        classEntity.setTeachers(teachers);
        assertEquals(2, classEntity.getTeachers().size());
        assertTrue(classEntity.getTeachers().stream()
                .anyMatch(t -> t.getName().equals("Max Mustermann")));
        assertTrue(classEntity.getTeachers().stream()
                .anyMatch(t -> t.getName().equals("John Doe")));
    }

    /**
     * Testet das Hinzufügen mehrerer Schüler zu einer Klasse.
     */
    @Test
    void testMultipleStudentsInClass() {
        // Schüler vorbereiten
        User student1 = new User();
        student1.setName("Erika Musterfrau");
        User student2 = new User();
        student2.setName("Jane Doe");

        Set<User> students = new HashSet<>();
        students.add(student1);
        students.add(student2);

        // Schüler setzen und überprüfen
        classEntity.setStudents(students);
        assertEquals(2, classEntity.getStudents().size());
        assertTrue(classEntity.getStudents().stream()
                .anyMatch(s -> s.getName().equals("Erika Musterfrau")));
        assertTrue(classEntity.getStudents().stream()
                .anyMatch(s -> s.getName().equals("Jane Doe")));
    }

    /**
     * Testet das Hinzufügen mehrerer Kurse zu einer Klasse.
     */
    @Test
    void testMultipleCoursesInClass() {
        // Kurse vorbereiten
        Course course1 = new Course();
        course1.setName("Mathematik");
        Course course2 = new Course();
        course2.setName("Physik");

        Set<Course> courses = new HashSet<>();
        courses.add(course1);
        courses.add(course2);

        // Kurse setzen und überprüfen
        classEntity.setCourses(courses);
        assertEquals(2, classEntity.getCourses().size());
        assertTrue(classEntity.getCourses().stream()
                .anyMatch(c -> c.getName().equals("Mathematik")));
        assertTrue(classEntity.getCourses().stream()
                .anyMatch(c -> c.getName().equals("Physik")));
    }

    /**
     * Testet eine Klasse ohne zugewiesene Beziehungen.
     */
    @Test
    void testEmptyClass() {
        assertNull(classEntity.getTeachers());
        assertNull(classEntity.getStudents());
        assertNull(classEntity.getCourses());
    }
}