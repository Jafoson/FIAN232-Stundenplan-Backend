package de.bbs2wob.pixeldesaster.Stundenplan.repository;

import de.bbs2wob.pixeldesaster.Stundenplan.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @Query("SELECT l FROM Lesson l WHERE l.course.id IN " +
            "(SELECT DISTINCT c.id FROM Course c " +
            "JOIN c.teachers t " +
            "WHERE t.id = :teacherId)")
    List<Lesson> findLessonsForTeacher(@Param("teacherId") Long teacherId);

    @Query("SELECT l FROM Lesson l WHERE l.course.id IN " +
            "(SELECT DISTINCT c.id FROM Course c " +
            "JOIN c.students s " +
            "WHERE s.id = :studentId)")
    List<Lesson> findLessonsForStudent(@Param("studentId") Long studentId);
}