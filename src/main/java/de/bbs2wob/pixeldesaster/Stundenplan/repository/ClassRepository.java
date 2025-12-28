package de.bbs2wob.pixeldesaster.Stundenplan.repository;

import de.bbs2wob.pixeldesaster.Stundenplan.model.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, Long> {

    @Query("SELECT c FROM ClassEntity c WHERE c.id IN " +
            "(SELECT DISTINCT c2.id FROM ClassEntity c2 " +
            "LEFT JOIN c2.teachers t " +
            "LEFT JOIN c2.students s " +
            "WHERE t.id = :userId OR s.id = :userId)")
    List<ClassEntity> findClassesForUser(@Param("userId") Long userId);
}