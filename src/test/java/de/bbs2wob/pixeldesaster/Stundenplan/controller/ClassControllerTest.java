package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.bbs2wob.pixeldesaster.Stundenplan.config.TestConfig;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.ClassRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.model.ClassEntity;
import de.bbs2wob.pixeldesaster.Stundenplan.service.ClassService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
@ExtendWith(MockitoExtension.class)
class ClassControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private ClassService classService;

    @Autowired
    private ObjectMapper objectMapper;

    private ClassEntity testClass;
    private ClassRequest testRequest;

    @BeforeEach
    void setUp() {
        testClass = new ClassEntity();
        testClass.setId(1L);
        testClass.setName("Testklasse");

        testRequest = new ClassRequest();
        testRequest.setName("Testklasse");
        testRequest.setTeachers(Arrays.asList(1L, 2L));
        testRequest.setStudents(Arrays.asList(3L, 4L));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllClasses_ShouldReturnClasses() throws Exception {
        List<ClassEntity> classes = Arrays.asList(testClass);
        when(classService.getAllClasses()).thenReturn(classes);

        mockMvc.perform(get("/api/schedule/classes/get/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testClass.getId()))
                .andExpect(jsonPath("$[0].name").value(testClass.getName()));
    }

    @Test
    @WithMockUser(roles = { "STUDENTS", "TEACHER" })
    void getDividedClasses_ShouldReturnClasses() throws Exception {
        List<ClassEntity> classes = Arrays.asList(testClass);
        when(classService.getDividedClasses()).thenReturn(classes);

        mockMvc.perform(get("/api/schedule/classes/get/divided"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testClass.getId()))
                .andExpect(jsonPath("$[0].name").value(testClass.getName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createClass_ShouldCreateClass() throws Exception {
        when(classService.createClass(any(ClassEntity.class))).thenReturn(testClass);

        mockMvc.perform(post("/api/schedule/classes/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testClass)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testClass.getId()))
                .andExpect(jsonPath("$.name").value(testClass.getName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateClass_ShouldUpdateClass() throws Exception {
        when(classService.updateClass(eq(1L), any(ClassRequest.class))).thenReturn(testClass);

        mockMvc.perform(put("/api/schedule/classes/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testClass.getId()))
                .andExpect(jsonPath("$.name").value(testClass.getName()));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllClasses_ShouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/schedule/classes/get/all"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllClasses_ShouldReturnUnauthorizedForNoUser() throws Exception {
        mockMvc.perform(get("/api/schedule/classes/get/all"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteClass_ShouldDeleteClass() throws Exception {
        mockMvc.perform(delete("/api/schedule/classes/delete/1"))
                .andExpect(status().isOk());
    }
}