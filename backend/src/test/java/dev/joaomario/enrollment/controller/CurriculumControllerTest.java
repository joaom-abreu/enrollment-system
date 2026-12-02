package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.exception.GlobalExceptionHandler;
import dev.joaomario.enrollment.service.CurriculumService;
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

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CurriculumControllerTest {

    @Mock
    private CurriculumService curriculumService;

    @InjectMocks
    private CurriculumController curriculumController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2027-02-03T13:30:00Z"), ZoneId.of("America/Sao_Paulo"));
        mockMvc = MockMvcBuilders.standaloneSetup(curriculumController)
                .setControllerAdvice(new GlobalExceptionHandler(fixedClock))
                .build();
    }

    @Test
    void invalidSemesterFormatReturns400WithFieldError() throws Exception {
        mockMvc.perform(post("/api/curricula")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semester\": \"2027-1\", \"startDate\": \"2027-02-01\", \"endDate\": \"2027-02-15\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.semester").value("O semestre deve estar no formato AAAA/1 ou AAAA/2."));
        verifyNoInteractions(curriculumService);
    }

    @Test
    void thirdSemesterIsRejected() throws Exception {
        mockMvc.perform(post("/api/curricula")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semester\": \"2027/3\", \"startDate\": \"2027-02-01\", \"endDate\": \"2027-02-15\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.semester").exists());
    }

    @Test
    void missingDatesReturn400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/curricula")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"semester\": \"2027/1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.startDate").value("Informe a data de início."))
                .andExpect(jsonPath("$.fieldErrors.endDate").value("Informe a data de fim."));
    }
}
