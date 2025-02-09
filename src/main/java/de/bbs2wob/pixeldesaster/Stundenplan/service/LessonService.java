package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Lesson;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.LessonRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }

    public List<Lesson> getAssignedLessons() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));

        boolean isTeacher = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals(RoleType.TEACHER.name()));

        if (isTeacher) {
            return lessonRepository.findLessonsForTeacher(user.getId());
        } else {
            return lessonRepository.findLessonsForStudent(user.getId());
        }
    }

    public Lesson createLesson(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    public Lesson updateLesson(Long id, Lesson lesson) {
        Lesson existingLesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Unterrichtsstunde nicht gefunden"));

        existingLesson.setName(lesson.getName());
        existingLesson.setStartzeit(lesson.getStartzeit());
        existingLesson.setEndzeit(lesson.getEndzeit());
        existingLesson.setCourse(lesson.getCourse());
        existingLesson.setRoom(lesson.getRoom());
        existingLesson.setSubstituteTeachers(lesson.getSubstituteTeachers());
        existingLesson.setNoted(lesson.getNoted());
        existingLesson.setCancelled(lesson.isCancelled());

        return lessonRepository.save(existingLesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Unterrichtsstunde nicht gefunden"));
        lessonRepository.deleteById(id);
    }

    public Lesson cancelLesson(Long id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Unterrichtsstunde nicht gefunden"));
        lesson.setCancelled(true);
        return lessonRepository.save(lesson);
    }
}