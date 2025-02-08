package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.model.Course;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Lesson;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.CourseRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.LessonRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class LessonSecurityService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void setCourseRepository(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public void setLessonRepository(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public boolean isTeacherInCourse(Long courseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication.getPrincipal() instanceof UserDetails)) {
            return false;
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElse(null);

        if (user == null) {
            return false;
        }

        Course course = courseRepository.findById(courseId)
                .orElse(null);

        if (course == null) {
            return false;
        }

        return course.getTeachers().contains(user);
    }

    public boolean isTeacherInLesson(Long lessonId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication.getPrincipal() instanceof UserDetails)) {
            return false;
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElse(null);

        if (user == null) {
            return false;
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElse(null);

        if (lesson == null) {
            return false;
        }

        return lesson.getCourse().getTeachers().contains(user);
    }
}