package de.bbs2wob.pixeldesaster.Stundenplan.repository;

import de.bbs2wob.pixeldesaster.Stundenplan.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("SELECT c FROM Course c WHERE c.id IN " +
            "(SELECT DISTINCT c2.id FROM Course c2 " +
            "LEFT JOIN c2.teachers t " +
            "LEFT JOIN c2.students s " +
            "WHERE t.id = :userId OR s.id = :userId)")
    List<Course> findCoursesForUser(@Param("userId") Long userId);
}