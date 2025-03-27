package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;
import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.model.*;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.CourseRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.LessonRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.service.LessonSecurityService;
import de.bbs2wob.pixeldesaster.Stundenplan.service.LessonService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
@ExtendWith(MockitoExtension.class)
class LessonControllerTest extends BaseControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private LessonService lessonService;

        @MockitoBean
        private LessonSecurityService lessonSecurityService;

        @MockitoBean
        private UserRepository userRepository;

        @MockitoBean
        private CourseRepository courseRepository;

        @MockitoBean
        private LessonRepository lessonRepository;

        @InjectMocks
        private LessonController lessonController;

        private ObjectMapper objectMapper;
        private User testTeacher;
        private User testStudent;
        private Course testCourse;
        private Lesson testLesson;
        private Room testRoom;

        @BeforeEach
        void setUp() {
                objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());

                // Lehrer erstellen
                testTeacher = new User();
                testTeacher.setId(1L);
                testTeacher.setName("Max Mustermann");
                testTeacher.setEmail("lehrer@test.de");
                Role teacherRole = new Role();
                teacherRole.setId(1L);
                teacherRole.setName(RoleType.TEACHER.name());
                Set<Role> teacherRoles = new HashSet<>();
                teacherRoles.add(teacherRole);
                testTeacher.setRoles(teacherRoles);

                // Schüler erstellen
                testStudent = new User();
                testStudent.setId(2L);
                testStudent.setName("Erika Musterfrau");
                testStudent.setEmail("student@test.de");
                Role studentRole = new Role();
                studentRole.setId(2L);
                studentRole.setName(RoleType.STUDENTS.name());
                Set<Role> studentRoles = new HashSet<>();
                studentRoles.add(studentRole);
                testStudent.setRoles(studentRoles);

                testRoom = new Room();
                testRoom.setId(1L);
                testRoom.setLocation("R101");

                testCourse = new Course();
                testCourse.setId(1L);
                testCourse.setName("Mathematik");
                Set<User> teachers = new HashSet<>();
                teachers.add(testTeacher);
                testCourse.setTeachers(teachers);
                Set<User> students = new HashSet<>();
                students.add(testStudent);
                testCourse.setStudents(students);

                testLesson = new Lesson();
                testLesson.setId(1L);
                testLesson.setName("Mathematik Stunde 1");
                testLesson.setCourse(testCourse);
                testLesson.setRoom(testRoom);
                testLesson.setStartzeit(LocalDateTime.now());
                testLesson.setEndzeit(LocalDateTime.now().plusHours(1));
                testLesson.setCancelled(false);

                when(userRepository.findByEmail("lehrer@test.de")).thenReturn(Optional.of(testTeacher));
                when(userRepository.findByEmail("student@test.de")).thenReturn(Optional.of(testStudent));
                when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
                when(lessonRepository.findById(1L)).thenReturn(Optional.of(testLesson));
                when(lessonSecurityService.isTeacherInCourse(anyLong())).thenReturn(true);
                when(lessonSecurityService.isTeacherInLesson(anyLong())).thenReturn(true);
        }

        @Test
        void getAllLessons_AsAdmin_ShouldReturnLessons() throws Exception {
                when(lessonService.getAllLessons()).thenReturn(List.of(testLesson));

                mockMvc.perform(get("/api/schedule/lessons/get/all")
                                .header("Authorization", getAdminToken()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(testLesson.getId()))
                                .andExpect(jsonPath("$[0].name").value(testLesson.getName()));
        }

        @Test
        void getAssignedLessons_AsTeacher_ShouldReturnLessons() throws Exception {
                when(lessonService.getAssignedLessons()).thenReturn(List.of(testLesson));

                mockMvc.perform(get("/api/schedule/lessons/get/assigned")
                                .header("Authorization", getTeacherToken()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(testLesson.getId()))
                                .andExpect(jsonPath("$[0].name").value(testLesson.getName()));
        }

        @Test
        void getAssignedLessons_AsStudent_ShouldReturnLessons() throws Exception {
                when(lessonService.getAssignedLessons()).thenReturn(List.of(testLesson));

                mockMvc.perform(get("/api/schedule/lessons/get/assigned")
                                .header("Authorization", getStudentToken()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(testLesson.getId()))
                                .andExpect(jsonPath("$[0].name").value(testLesson.getName()));
        }

        @Test
        void createLesson_AsAdmin_ShouldCreateLesson() throws Exception {
                when(lessonService.createLesson(any(Lesson.class))).thenReturn(testLesson);

                mockMvc.perform(post("/api/schedule/lessons/create")
                                .header("Authorization", getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testLesson)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(testLesson.getId()))
                                .andExpect(jsonPath("$.name").value(testLesson.getName()));
        }

        @Test
        void createLesson_AsTeacher_WithPermission_ShouldCreateLesson() throws Exception {
                when(lessonService.createLesson(any(Lesson.class))).thenReturn(testLesson);
                when(lessonSecurityService.isTeacherInCourse(anyLong())).thenReturn(true);

                mockMvc.perform(post("/api/schedule/lessons/create")
                                .header("Authorization", getTeacherToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testLesson)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(testLesson.getId()))
                                .andExpect(jsonPath("$.name").value(testLesson.getName()));
        }

        @Test
        void createLesson_AsTeacher_WithoutPermission_ShouldReturnForbidden() throws Exception {
                when(lessonSecurityService.isTeacherInCourse(anyLong())).thenReturn(false);

                mockMvc.perform(post("/api/schedule/lessons/create")
                                .header("Authorization", getTeacherToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testLesson)))
                                .andExpect(status().isForbidden());
        }

        @Test
        void updateLesson_WithInvalidId_ShouldReturnNotFound() throws Exception {
                when(lessonService.updateLesson(eq(999L), any(Lesson.class)))
                                .thenThrow(new EntityNotFoundException("Unterrichtsstunde nicht gefunden"));

                mockMvc.perform(put("/api/schedule/lessons/update/999")
                                .header("Authorization", getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testLesson)))
                                .andExpect(status().isNotFound());
        }

        @Test
        void cancelLesson_AsAdmin_ShouldCancelLesson() throws Exception {
                testLesson.setCancelled(true);
                when(lessonService.cancelLesson(anyLong())).thenReturn(testLesson);

                mockMvc.perform(put("/api/schedule/lessons/cancel/1")
                                .header("Authorization", getAdminToken()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.cancelled").value(true));
        }

        @Test
        void cancelLesson_AsTeacher_WithoutPermission_ShouldReturnForbidden() throws Exception {
                when(lessonSecurityService.isTeacherInLesson(anyLong())).thenReturn(false);

                mockMvc.perform(put("/api/schedule/lessons/cancel/1")
                                .header("Authorization", getTeacherToken()))
                                .andExpect(status().isForbidden());
        }

        @Test
        void getAllEndpoints_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
                mockMvc.perform(get("/api/schedule/lessons/get/all"))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(get("/api/schedule/lessons/get/assigned"))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(post("/api/schedule/lessons/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testLesson)))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(put("/api/schedule/lessons/update/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testLesson)))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(delete("/api/schedule/lessons/delete/1"))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(put("/api/schedule/lessons/cancel/1"))
                                .andExpect(status().isUnauthorized());
        }
}