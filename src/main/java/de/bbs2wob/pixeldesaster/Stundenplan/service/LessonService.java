package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.dto.LessonDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.LessonGroupDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.LessonUpdateDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Lesson;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Room;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.LessonRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoomRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;

@Service
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }

    public List<LessonGroupDTO> getAssignedLessons() {
        final int currentWeek = LocalDate.now().get(WeekFields.ISO.weekOfWeekBasedYear());
        final int currentYear = LocalDate.now().getYear();
        return getAssignedLessonsByWeek(currentWeek, currentYear);
    }

    public List<LessonGroupDTO> getAssignedLessonsByWeek(Integer weekNumber, Integer year) {
        final int week = weekNumber != null ? weekNumber : LocalDate.now().get(WeekFields.ISO.weekOfWeekBasedYear());
        final int currentYear = year != null ? year : LocalDate.now().getYear();
        return getAssignedLessonsByWeekRange(week, week, currentYear);
    }

    public List<LessonGroupDTO> getAssignedLessonsByWeekRange(Integer startWeek, Integer endWeek, Integer year) {
        final int start = startWeek != null ? startWeek : LocalDate.now().get(WeekFields.ISO.weekOfWeekBasedYear());
        final int end = endWeek != null ? endWeek : start;
        final int currentYear = year != null ? year : LocalDate.now().getYear();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));

        List<Lesson> lessons;
        boolean isTeacher = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals(RoleType.TEACHER.name()));

        if (isTeacher) {
            lessons = lessonRepository.findLessonsForTeacher(user.getId());
        } else {
            lessons = lessonRepository.findLessonsForStudent(user.getId());
        }

        // Filtere nach Kalenderwochen-Bereich und Jahr
        lessons = lessons.stream()
                .filter(lesson -> {
                    int lessonWeek = lesson.getStartzeit().get(WeekFields.ISO.weekOfWeekBasedYear());
                    int lessonYear = lesson.getStartzeit().getYear();
                    return lessonWeek >= start && lessonWeek <= end && lessonYear == currentYear;
                })
                .collect(Collectors.toList());

        // Gruppiere Lektionen nach Datum
        Map<LocalDate, List<Lesson>> lessonsByDate = lessons.stream()
                .collect(Collectors.groupingBy(lesson -> lesson.getStartzeit().toLocalDate()));

        // Konvertiere zu LessonGroupDTO
        return lessonsByDate.entrySet().stream()
                .map(entry -> {
                    LessonGroupDTO groupDTO = new LessonGroupDTO();
                    groupDTO.setDate(entry.getKey());

                    List<LessonDTO> lessonDTOs = entry.getValue().stream()
                            .map(lesson -> {
                                LessonDTO dto = new LessonDTO();
                                dto.setStartdate(lesson.getStartzeit());
                                dto.setEnddate(lesson.getEndzeit());
                                dto.setName(lesson.getCourse().getName());
                                dto.setTeacher(lesson.getCourse().getTeachers().stream()
                                        .map(teacher -> teacher.getName() + " " + teacher.getLastname())
                                        .collect(Collectors.joining(", ")));
                                dto.setSubstituteTeacher(lesson.getSubstituteTeachers().stream()
                                        .map(teacher -> teacher.getName() + " " + teacher.getLastname())
                                        .collect(Collectors.joining(", ")));
                                dto.setRoom(lesson.getRoom().getLocation());
                                dto.setRoomId(lesson.getRoom().getId());
                                dto.setId(lesson.getId());
                                dto.setCancelled(lesson.isCancelled());
                                return dto;
                            })
                            .collect(Collectors.toList());

                    groupDTO.setData(lessonDTOs);
                    return groupDTO;
                })
                .sorted(Comparator.comparing(LessonGroupDTO::getDate))
                .collect(Collectors.toList());
    }

    public Lesson createLesson(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson updateLesson(Long id, LessonUpdateDTO lessonUpdateDTO) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unterrichtsstunde nicht gefunden"));

        if (lessonUpdateDTO.getName() != null) {
            lesson.setName(lessonUpdateDTO.getName());
        }
        if (lessonUpdateDTO.getStartTime() != null) {
            lesson.setStartzeit(LocalDateTime.parse(lessonUpdateDTO.getStartTime(), DateTimeFormatter.ISO_DATE_TIME));
        }
        if (lessonUpdateDTO.getEndTime() != null) {
            lesson.setEndzeit(LocalDateTime.parse(lessonUpdateDTO.getEndTime(), DateTimeFormatter.ISO_DATE_TIME));
        }
        if (lessonUpdateDTO.getSubstituteTeacherId() != null) {
            User substituteTeacher = userRepository.findById(lessonUpdateDTO.getSubstituteTeacherId())
                    .orElseThrow(() -> new RuntimeException("Vertretungslehrer nicht gefunden"));
            lesson.setSubstituteTeachers(Collections.singleton(substituteTeacher));
        }
        if (lessonUpdateDTO.getRoomId() != null) {
            Room room = roomRepository.findById(lessonUpdateDTO.getRoomId())
                    .orElseThrow(() -> new RuntimeException("Raum nicht gefunden"));
            lesson.setRoom(room);
        }

        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Unterrichtsstunde nicht gefunden"));
        lessonRepository.deleteById(id);
    }

    public Lesson cancelLesson(Long id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Unterrichtsstunde nicht gefunden"));
        lesson.setCancelled(!lesson.isCancelled());
        return lessonRepository.save(lesson);
    }
}