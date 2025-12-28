package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Course;
import de.bbs2wob.pixeldesaster.Stundenplan.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
@ExtendWith(MockitoExtension.class)
class CourseControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock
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

        // Mock standard service responses
        when(courseService.getAllCourses()).thenReturn(Arrays.asList(testCourse));
        when(courseService.getAssignedCourses()).thenReturn(Arrays.asList(testCourse));
        when(courseService.createCourse(any(Course.class))).thenReturn(testCourse);
        when(courseService.updateCourse(eq(1L), any(Course.class))).thenReturn(testCourse);
    }

    @Test
    void getAllCourses_ShouldReturnCourses() throws Exception {
        mockMvc.perform(get("/api/schedule/courses/get/all")
                .header("Authorization", getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testCourse.getId()))
                .andExpect(jsonPath("$[0].name").value(testCourse.getName()));
    }

    @Test
    void getAssignedCourses_ShouldReturnCourses() throws Exception {
        mockMvc.perform(get("/api/schedule/courses/get/assigned")
                .header("Authorization", getStudentToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testCourse.getId()))
                .andExpect(jsonPath("$[0].name").value(testCourse.getName()));
    }

    @Test
    void createCourse_ShouldCreateCourse() throws Exception {
        mockMvc.perform(post("/api/schedule/courses/create")
                .header("Authorization", getAdminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testCourse)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testCourse.getId()))
                .andExpect(jsonPath("$.name").value(testCourse.getName()));
    }

    @Test
    void updateCourse_ShouldUpdateCourse() throws Exception {
        mockMvc.perform(put("/api/schedule/courses/update/1")
                .header("Authorization", getAdminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testCourse)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testCourse.getId()))
                .andExpect(jsonPath("$.name").value(testCourse.getName()));
    }

    @Test
    void deleteCourse_ShouldDeleteCourse() throws Exception {
        mockMvc.perform(delete("/api/schedule/courses/delete/1")
                .header("Authorization", getAdminToken()))
                .andExpect(status().isOk());
    }

    @Test
    void getAllCourses_ShouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/schedule/courses/get/all")
                .header("Authorization", getStudentToken()))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllCourses_ShouldReturnUnauthorizedForNoUser() throws Exception {
        mockMvc.perform(get("/api/schedule/courses/get/all"))
                .andExpect(status().isUnauthorized());
    }
}