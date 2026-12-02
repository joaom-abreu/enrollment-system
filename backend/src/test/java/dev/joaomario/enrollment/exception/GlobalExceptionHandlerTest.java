package dev.joaomario.enrollment.exception;

import com.mongodb.MongoTimeoutException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo"));
        mockMvc = MockMvcBuilders.standaloneSetup(new FakeController())
                .setControllerAdvice(new GlobalExceptionHandler(fixedClock))
                .build();
    }

    @Test
    void notFoundExceptionReturns404WithFullErrorBody() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Disciplina não encontrada."))
                .andExpect(jsonPath("$.path").value("/test/not-found"))
                .andExpect(jsonPath("$.timestamp").value("2027-02-03T13:30:00Z"))
                .andExpect(jsonPath("$.fieldErrors", anEmptyMap()));
    }

    @Test
    void noResourceFoundExceptionReturns404WithGenericMessage() throws Exception {
        mockMvc.perform(get("/test/no-resource"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Recurso não encontrado."));
    }

    @Test
    void businessRuleExceptionReturns409() throws Exception {
        mockMvc.perform(get("/test/business-rule"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Inscrições encerradas: a disciplina atingiu 60 alunos."))
                .andExpect(jsonPath("$.fieldErrors", anEmptyMap()));
    }

    @Test
    void businessRuleExceptionWithFieldReturns409WithFieldError() throws Exception {
        mockMvc.perform(get("/test/business-rule-field"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Já existe uma disciplina com este código."))
                .andExpect(jsonPath("$.fieldErrors.code").value("Já existe uma disciplina com este código."));
    }

    @Test
    void forbiddenExceptionReturns403() throws Exception {
        mockMvc.perform(get("/test/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Você não tem acesso a esta turma."));
    }

    @Test
    void invalidCredentialsExceptionReturns401WithFixedMessage() throws Exception {
        mockMvc.perform(get("/test/invalid-credentials"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuário ou senha inválidos."));
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Dados inválidos. Confira os campos destacados."))
                .andExpect(jsonPath("$.fieldErrors.name").value("O nome é obrigatório."));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{name"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Corpo da requisição inválido."));
    }

    @Test
    void invalidPathParameterReturns400WithParameterName() throws Exception {
        mockMvc.perform(get("/test/items/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parâmetro inválido: id."));
    }

    @Test
    void springDatabaseFailureReturns503() throws Exception {
        mockMvc.perform(get("/test/database-failure"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Não foi possível conectar ao banco de dados."));
    }

    @Test
    void mongoDriverFailureReturns503() throws Exception {
        mockMvc.perform(get("/test/mongo-timeout"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Não foi possível conectar ao banco de dados."));
    }

    @Test
    void unexpectedExceptionReturns500WithoutInternalDetails() throws Exception {
        mockMvc.perform(get("/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Erro interno no servidor."));
    }

    record SampleRequest(@NotBlank(message = "O nome é obrigatório.") String name) {
    }

    @RestController
    static class FakeController {

        @GetMapping("/test/not-found")
        void notFound() {
            throw new NotFoundException("Disciplina não encontrada.");
        }

        @GetMapping("/test/no-resource")
        void noResource() throws NoResourceFoundException {
            throw new NoResourceFoundException(HttpMethod.GET, "/test/no-resource", "test/no-resource");
        }

        @GetMapping("/test/business-rule")
        void businessRule() {
            throw new BusinessRuleException("Inscrições encerradas: a disciplina atingiu 60 alunos.");
        }

        @GetMapping("/test/business-rule-field")
        void businessRuleWithField() {
            throw new BusinessRuleException("Já existe uma disciplina com este código.", "code");
        }

        @GetMapping("/test/forbidden")
        void forbidden() {
            throw new ForbiddenException("Você não tem acesso a esta turma.");
        }

        @GetMapping("/test/invalid-credentials")
        void invalidCredentials() {
            throw new InvalidCredentialsException();
        }

        @PostMapping("/test/validation")
        void validation(@Valid @RequestBody SampleRequest request) {
        }

        @GetMapping("/test/items/{id}")
        void item(@PathVariable Long id) {
        }

        @GetMapping("/test/database-failure")
        void databaseFailure() {
            throw new DataAccessResourceFailureException("Atlas inacessível");
        }

        @GetMapping("/test/mongo-timeout")
        void mongoTimeout() {
            throw new MongoTimeoutException("Timed out while waiting for a server");
        }

        @GetMapping("/test/unexpected")
        void unexpected() {
            throw new IllegalStateException("detalhe interno");
        }
    }
}
