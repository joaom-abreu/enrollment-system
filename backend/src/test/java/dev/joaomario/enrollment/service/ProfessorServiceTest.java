package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.auth.UserSummaryResponse;
import dev.joaomario.enrollment.dto.professor.ProfessorCreateRequest;
import dev.joaomario.enrollment.dto.professor.ProfessorResponse;
import dev.joaomario.enrollment.dto.professor.ProfessorUpdateRequest;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.ProfessorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.RecordComponent;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfessorServiceTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");

    @Mock
    private ProfessorRepository professorRepository;

    @Mock
    private CurriculumRepository curriculumRepository;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private ProfessorService professorService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo"));
        professorService = new ProfessorService(professorRepository, curriculumRepository, userService,
                passwordEncoder, fixedClock);
    }

    @Test
    void createsProfessorWithHashedPassword() {
        when(userService.isUsernameTaken("prof.ana")).thenReturn(false);
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash-bcrypt");
        when(professorRepository.save(any(Professor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfessorResponse response = professorService.create(
                new ProfessorCreateRequest("prof.ana", "senha-forte", " Ana Ribeiro "));

        assertThat(response.username()).isEqualTo("prof.ana");
        assertThat(response.name()).isEqualTo("Ana Ribeiro");
        verify(professorRepository).save(argThat(professor ->
                professor.getPasswordHash().equals("hash-bcrypt") && professor.getCreatedAt().equals(NOW)));
    }

    @Test
    void rejectsUsernameAlreadyUsedByAStudent() {
        when(userService.isUsernameTaken("aluno.maria")).thenReturn(true);

        assertThatThrownBy(() -> professorService.create(
                new ProfessorCreateRequest("aluno.maria", "senha-forte", "Outro Nome")))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("field").isEqualTo("username");
        verify(professorRepository, never()).save(any());
    }

    @Test
    void blankPasswordOnUpdateKeepsTheOldHash() {
        Professor professor = new Professor("prof.ana", "hash-antigo", "Ana", NOW);
        when(professorRepository.findById("professor-1")).thenReturn(Optional.of(professor));
        when(professorRepository.save(professor)).thenReturn(professor);

        professorService.update("professor-1", new ProfessorUpdateRequest("Ana Ribeiro", ""));

        assertThat(professor.getPasswordHash()).isEqualTo("hash-antigo");
        assertThat(professor.getName()).isEqualTo("Ana Ribeiro");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void rejectsDeletingProfessorWithOfferings() {
        Professor professor = new Professor("prof.ana", "hash", "Ana", NOW);
        when(professorRepository.findById("professor-1")).thenReturn(Optional.of(professor));
        when(curriculumRepository.existsByOfferingsProfessorId("professor-1")).thenReturn(true);

        assertThatThrownBy(() -> professorService.delete("professor-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Não é possível excluir um professor com ofertas em algum currículo.");
        verify(professorRepository, never()).delete(any());
    }

    @Test
    void deletingUnknownProfessorThrowsNotFound() {
        when(professorRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> professorService.delete("missing"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Professor não encontrado.");
    }

    @Test
    void userResponsesHaveNoPasswordField() {
        Stream<RecordComponent> components = Stream.of(ProfessorResponse.class, UserSummaryResponse.class)
                .flatMap(type -> Stream.of(type.getRecordComponents()));

        assertThat(components.map(RecordComponent::getName))
                .noneMatch(name -> name.toLowerCase().contains("password"));
    }
}
