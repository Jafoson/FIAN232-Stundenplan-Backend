// package de.bbs2wob.pixeldesaster.Stundenplan.controller;

// import com.fasterxml.jackson.databind.ObjectMapper;
// import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
// import de.bbs2wob.pixeldesaster.Stundenplan.config.SecurityConfig;
// import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;
// import de.bbs2wob.pixeldesaster.Stundenplan.model.*;
// import de.bbs2wob.pixeldesaster.Stundenplan.repository.*;
// import de.bbs2wob.pixeldesaster.Stundenplan.service.*;
// import jakarta.persistence.EntityNotFoundException;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import
// org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.context.annotation.Import;
// import org.springframework.http.MediaType;
// import org.springframework.security.test.context.support.WithMockUser;
// import org.springframework.test.web.servlet.MockMvc;

// import java.time.LocalDateTime;
// import java.util.*;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyLong;
// import static org.mockito.Mockito.*;
// import static
// org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static
// org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @SpringBootTest
// @AutoConfigureMockMvc
// @Import({ TestConfig.class})
// public class LessonControllerTest {

// @Autowired
// private MockMvc mockMvc;

// @MockBean
// private LessonService lessonService;

// @MockBean
// private LessonSecurityService lessonSecurityService;

// @MockBean
// private UserRepository userRepository;

// @MockBean
// private CourseRepository courseRepository;

// @MockBean
// private LessonRepository lessonRepository;

// private ObjectMapper objectMapper;
// private User testUser;
// private Course testCourse;
// private Lesson testLesson;
// private Room testRoom;

// @BeforeEach
// void setUp() {
// objectMapper = new ObjectMapper();
// objectMapper.registerModule(new JavaTimeModule());

// testUser = new User();
// testUser.setId(1L);
// testUser.setEmail("lehrer@test.de");
// testUser.setName("Test");
// testUser.setLastname("Lehrer");

// Role teacherRole = new Role();
// teacherRole.setId(1L);
// teacherRole.setName("TEACHER");
// Set<Role> roles = new HashSet<>();
// roles.add(teacherRole);
// testUser.setRoles(roles);

// testRoom = new Room();
// testRoom.setId(1L);
// testRoom.setLocation("R101");

// testCourse = new Course();
// testCourse.setId(1L);
// testCourse.setName("Mathematik");
// Set<User> teachers = new HashSet<>();
// teachers.add(testUser);
// testCourse.setTeachers(teachers);

// testLesson = new Lesson();
// testLesson.setId(1L);
// testLesson.setName("Mathematik Stunde 1");
// testLesson.setCourse(testCourse);
// testLesson.setRoom(testRoom);
// testLesson.setStartzeit(LocalDateTime.now());
// testLesson.setEndzeit(LocalDateTime.now().plusHours(1));
// testLesson.setCancelled(false);

// when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
// when(courseRepository.findById(anyLong())).thenReturn(Optional.of(testCourse));
// when(lessonRepository.findById(anyLong())).thenReturn(Optional.of(testLesson));
// when(lessonSecurityService.isTeacherInCourse(anyLong())).thenReturn(true);
// when(lessonSecurityService.isTeacherInLesson(anyLong())).thenReturn(true);
// }

// @Test
// @WithMockUser(roles = "ADMIN")
// void getAllLessons_AsAdmin_ShouldReturnLessons() throws Exception {
// List<Lesson> lessons = Collections.singletonList(testLesson);
// when(lessonService.getAllLessons()).thenReturn(lessons);

// mockMvc.perform(get("/api/schedule/lessons/get/all"))
// .andExpect(status().isOk())
// .andExpect(content().contentType(MediaType.APPLICATION_JSON))
// .andExpect(jsonPath("$[0].id").value(testLesson.getId()))
// .andExpect(jsonPath("$[0].name").value(testLesson.getName()))
// .andExpect(jsonPath("$[0].cancelled").value(testLesson.isCancelled()));

// verify(lessonService, times(1)).getAllLessons();
// }

// @Test
// @WithMockUser(roles = "TEACHER")
// void getAssignedLessons_AsTeacher_ShouldReturnLessons() throws Exception {
// List<Lesson> lessons = Collections.singletonList(testLesson);
// when(lessonService.getAssignedLessons()).thenReturn(lessons);

// mockMvc.perform(get("/api/schedule/lessons/get/assigned"))
// .andExpect(status().isOk())
// .andExpect(content().contentType(MediaType.APPLICATION_JSON))
// .andExpect(jsonPath("$[0].id").value(testLesson.getId()))
// .andExpect(jsonPath("$[0].name").value(testLesson.getName()))
// .andExpect(jsonPath("$[0].course.id").value(testCourse.getId()));

// verify(lessonService, times(1)).getAssignedLessons();
// }

// @Test
// @WithMockUser(roles = "STUDENTS")
// void getAssignedLessons_AsStudent_ShouldReturnForbidden() throws Exception {
// mockMvc.perform(get("/api/schedule/lessons/get/assigned"))
// .andExpect(status().isForbidden());

// verify(lessonService, never()).getAssignedLessons();
// }

// @Test
// @WithMockUser(roles = "ADMIN")
// void createLesson_AsAdmin_ShouldCreateLesson() throws Exception {
// when(lessonService.createLesson(any(Lesson.class))).thenReturn(testLesson);

// mockMvc.perform(post("/api/schedule/lessons/create")
// .contentType(MediaType.APPLICATION_JSON)
// .content(objectMapper.writeValueAsString(testLesson)))
// .andExpect(status().isOk())
// .andExpect(jsonPath("$.id").value(testLesson.getId()))
// .andExpect(jsonPath("$.name").value(testLesson.getName()))
// .andExpect(jsonPath("$.course.id").value(testCourse.getId()))
// .andExpect(jsonPath("$.room.id").value(testRoom.getId()));

// verify(lessonService, times(1)).createLesson(any(Lesson.class));
// }

// @Test
// @WithMockUser(roles = "TEACHER")
// void createLesson_AsTeacher_WithPermission_ShouldCreateLesson() throws
// Exception {
// when(lessonService.createLesson(any(Lesson.class))).thenReturn(testLesson);
// when(lessonSecurityService.isTeacherInCourse(anyLong())).thenReturn(true);

// mockMvc.perform(post("/api/schedule/lessons/create")
// .contentType(MediaType.APPLICATION_JSON)
// .content(objectMapper.writeValueAsString(testLesson)))
// .andExpect(status().isOk())
// .andExpect(jsonPath("$.id").value(testLesson.getId()));

// verify(lessonSecurityService, times(1)).isTeacherInCourse(anyLong());
// verify(lessonService, times(1)).createLesson(any(Lesson.class));
// }

// @Test
// @WithMockUser(roles = "TEACHER")
// void createLesson_AsTeacher_WithoutPermission_ShouldReturnForbidden() throws
// Exception {
// when(lessonSecurityService.isTeacherInCourse(anyLong())).thenReturn(false);

// mockMvc.perform(post("/api/schedule/lessons/create")
// .contentType(MediaType.APPLICATION_JSON)
// .content(objectMapper.writeValueAsString(testLesson)))
// .andExpect(status().isForbidden());

// verify(lessonService, never()).createLesson(any(Lesson.class));
// }

// @Test
// @WithMockUser(roles = "ADMIN")
// void updateLesson_WithInvalidId_ShouldReturnNotFound() throws Exception {
// when(lessonService.updateLesson(anyLong(), any(Lesson.class)))
// .thenThrow(new EntityNotFoundException("Unterrichtsstunde nicht gefunden"));

// mockMvc.perform(put("/api/schedule/lessons/update/999")
// .contentType(MediaType.APPLICATION_JSON)
// .content(objectMapper.writeValueAsString(testLesson)))
// .andExpect(status().isNotFound());
// }

// @Test
// @WithMockUser(roles = "ADMIN")
// void cancelLesson_AsAdmin_ShouldCancelLesson() throws Exception {
// testLesson.setCancelled(true);
// when(lessonService.cancelLesson(anyLong())).thenReturn(testLesson);

// mockMvc.perform(put("/api/schedule/lessons/cancel/1"))
// .andExpect(status().isOk())
// .andExpect(jsonPath("$.cancelled").value(true));

// verify(lessonService, times(1)).cancelLesson(anyLong());
// }

// @Test
// @WithMockUser(roles = "TEACHER")
// void cancelLesson_AsTeacher_WithoutPermission_ShouldReturnForbidden() throws
// Exception {
// when(lessonSecurityService.isTeacherInLesson(anyLong())).thenReturn(false);

// mockMvc.perform(put("/api/schedule/lessons/cancel/1"))
// .andExpect(status().isForbidden());

// verify(lessonService, never()).cancelLesson(anyLong());
// }

// @Test
// void getAllEndpoints_WithoutAuth_ShouldReturnUnauthorized() throws Exception
// {
// mockMvc.perform(get("/api/schedule/lessons/get/all"))
// .andExpect(status().isUnauthorized());

// mockMvc.perform(get("/api/schedule/lessons/get/assigned"))
// .andExpect(status().isUnauthorized());

// mockMvc.perform(post("/api/schedule/lessons/create"))
// .andExpect(status().isUnauthorized());

// mockMvc.perform(put("/api/schedule/lessons/update/1"))
// .andExpect(status().isUnauthorized());

// mockMvc.perform(delete("/api/schedule/lessons/delete/1"))
// .andExpect(status().isUnauthorized());

// mockMvc.perform(put("/api/schedule/lessons/cancel/1"))
// .andExpect(status().isUnauthorized());
// }
// }