package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Course;
import de.bbs2wob.pixeldesaster.Stundenplan.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CourseService courseService;

    private Course testCourse;

    @BeforeEach
    void setUp() {
        testCourse = new Course();
        testCourse.setId(1L);
        testCourse.setName("Testkurs");
        testCourse.setTeachers(new HashSet<>());
        testCourse.setStudents(new HashSet<>());
        testCourse.setLessons(new HashSet<>());
        testCourse.setExams(new HashSet<>());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllCourses_ShouldReturnCourses() throws Exception {
        List<Course> courses = Arrays.asList(testCourse);
        when(courseService.getAllCourses()).thenReturn(courses);

        mockMvc.perform(get("/api/schedule/courses/get/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testCourse.getId()))
                .andExpect(jsonPath("$[0].name").value(testCourse.getName()));
    }

    @Test
    @WithMockUser(roles = { "STUDENTS", "TEACHER" })
    void getAssignedCourses_ShouldReturnCourses() throws Exception {
        List<Course> courses = Arrays.asList(testCourse);
        when(courseService.getAssignedCourses()).thenReturn(courses);

        mockMvc.perform(get("/api/schedule/courses/get/assigned"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testCourse.getId()))
                .andExpect(jsonPath("$[0].name").value(testCourse.getName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_ShouldCreateCourse() throws Exception {
        when(courseService.createCourse(any(Course.class))).thenReturn(testCourse);

        mockMvc.perform(post("/api/schedule/courses/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testCourse)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testCourse.getId()))
                .andExpect(jsonPath("$.name").value(testCourse.getName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateCourse_ShouldUpdateCourse() throws Exception {
        when(courseService.updateCourse(eq(1L), any(Course.class))).thenReturn(testCourse);

        mockMvc.perform(put("/api/schedule/courses/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testCourse)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testCourse.getId()))
                .andExpect(jsonPath("$.name").value(testCourse.getName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCourse_ShouldDeleteCourse() throws Exception {
        mockMvc.perform(delete("/api/schedule/courses/delete/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllCourses_ShouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/schedule/courses/get/all"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllCourses_ShouldReturnUnauthorizedForNoUser() throws Exception {
        mockMvc.perform(get("/api/schedule/courses/get/all"))
                .andExpect(status().isUnauthorized());
    }
}