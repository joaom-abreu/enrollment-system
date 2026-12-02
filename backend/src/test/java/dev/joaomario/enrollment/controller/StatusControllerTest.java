package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.dto.status.StatusResponse;
import dev.joaomario.enrollment.service.StatusService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StatusControllerTest {

    @Mock
    private StatusService statusService;

    @InjectMocks
    private StatusController statusController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(statusController).build();
    }

    @Test
    void returnsMongoDbOnlineWhenDatabaseResponds() throws Exception {
        when(statusService.getStatus()).thenReturn(new StatusResponse("online", "online"));

        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.backend").value("online"))
                .andExpect(jsonPath("$.mongodb").value("online"));
    }

    @Test
    void returnsMongoDbOfflineWhenDatabaseDoesNotRespond() throws Exception {
        when(statusService.getStatus()).thenReturn(new StatusResponse("online", "offline"));

        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.backend").value("online"))
                .andExpect(jsonPath("$.mongodb").value("offline"));
    }
}
