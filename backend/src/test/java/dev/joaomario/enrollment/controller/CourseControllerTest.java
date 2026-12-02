package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.dto.course.CourseRequest;
import dev.joaomario.enrollment.dto.course.CourseResponse;
import dev.joaomario.enrollment.exception.GlobalExceptionHandler;
import dev.joaomario.enrollment.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CourseControllerTest {

    @Mock
    private CourseService courseService;

    @InjectMocks
    private CourseController courseController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2027-02-03T13:30:00Z"), ZoneId.of("America/Sao_Paulo"));
        mockMvc = MockMvcBuilders.standaloneSetup(courseController)
                .setControllerAdvice(new GlobalExceptionHandler(fixedClock))
                .build();
    }

    @Test
    void validCourseReturns201WithCreatedCourse() throws Exception {
        when(courseService.create(any(CourseRequest.class)))
                .thenReturn(new CourseResponse("course-1", "Engenharia de Software", 240, 0));

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Engenharia de Software\", \"credits\": 240}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("course-1"))
                .andExpect(jsonPath("$.name").value("Engenharia de Software"))
                .andExpect(jsonPath("$.disciplineCount").value(0));
    }

    @Test
    void invalidCourseReturns400WithFieldErrorsAndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"credits\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("Informe o nome do curso."))
                .andExpect(jsonPath("$.fieldErrors.credits").value("O curso deve ter pelo menos 1 crédito."));
        verifyNoInteractions(courseService);
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/courses/course-1"))
                .andExpect(status().isNoContent());
    }
}
