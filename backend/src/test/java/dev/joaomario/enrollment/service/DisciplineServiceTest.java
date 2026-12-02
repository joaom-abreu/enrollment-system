package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.discipline.DisciplineRequest;
import dev.joaomario.enrollment.dto.discipline.DisciplineResponse;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisciplineServiceTest {

    @Mock
    private DisciplineRepository disciplineRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CurriculumRepository curriculumRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private DisciplineService disciplineService;

    private Course softwareEngineering() {
        Course course = new Course("Engenharia de Software", 240);
        ReflectionTestUtils.setField(course, "id", "course-1");
        return course;
    }

    @Test
    void savesCodeInUpperCase() {
        when(disciplineRepository.existsByCode("ES-201")).thenReturn(false);
        when(courseRepository.findById("course-1")).thenReturn(Optional.of(softwareEngineering()));
        when(disciplineRepository.save(any(Discipline.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DisciplineResponse response = disciplineService.create(
                new DisciplineRequest(" es-201 ", "Programação Modular", 4, "course-1"));

        ArgumentCaptor<Discipline> saved = ArgumentCaptor.forClass(Discipline.class);
        verify(disciplineRepository).save(saved.capture());
        assertThat(saved.getValue().getCode()).isEqualTo("ES-201");
        assertThat(response.courseName()).isEqualTo("Engenharia de Software");
    }

    @Test
    void rejectsDuplicateCodeIgnoringCaseWithFieldError() {
        when(disciplineRepository.existsByCode("ES-201")).thenReturn(true);

        assertThatThrownBy(() -> disciplineService.create(
                new DisciplineRequest("es-201", "Outra disciplina", 4, "course-1")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Já existe uma disciplina com este código.")
                .extracting("field").isEqualTo("code");
        verify(disciplineRepository, never()).save(any());
    }

    @Test
    void rejectsUnknownCourse() {
        when(disciplineRepository.existsByCode("ES-201")).thenReturn(false);
        when(courseRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> disciplineService.create(
                new DisciplineRequest("ES-201", "Programação Modular", 4, "missing")))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Curso não encontrado.");
        verify(disciplineRepository, never()).save(any());
    }

    @Test
    void listFilteredByCourseIncludesCourseName() {
        Course course = softwareEngineering();
        Discipline discipline = new Discipline("ES-201", "Programação Modular", 4, "course-1");
        when(disciplineRepository.findByCourseIdOrderByCodeAsc("course-1")).thenReturn(List.of(discipline));
        when(courseRepository.findAll()).thenReturn(List.of(course));

        List<DisciplineResponse> response = disciplineService.list("course-1");

        assertThat(response).extracting(DisciplineResponse::code, DisciplineResponse::courseName)
                .containsExactly(tuple("ES-201", "Engenharia de Software"));
    }

    @Test
    void rejectsDeletingDisciplineThatIsInACurriculum() {
        Discipline discipline = new Discipline("ES-201", "Programação Modular", 4, "course-1");
        when(disciplineRepository.findById("d-1")).thenReturn(Optional.of(discipline));
        when(curriculumRepository.existsByOfferingsDisciplineId("d-1")).thenReturn(true);

        assertThatThrownBy(() -> disciplineService.delete("d-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Não é possível excluir uma disciplina que está em algum currículo.");
        verify(disciplineRepository, never()).delete(any());
    }

    @Test
    void rejectsDeletingDisciplineThatHasEnrollmentsInAnyStatus() {
        Discipline discipline = new Discipline("ES-201", "Programação Modular", 4, "course-1");
        when(disciplineRepository.findById("d-1")).thenReturn(Optional.of(discipline));
        when(curriculumRepository.existsByOfferingsDisciplineId("d-1")).thenReturn(false);
        when(enrollmentRepository.existsByDisciplineId("d-1")).thenReturn(true);

        assertThatThrownBy(() -> disciplineService.delete("d-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Esta disciplina tem matrículas e não pode ser excluída.");
        verify(disciplineRepository, never()).delete(any());
    }

    @Test
    void deletesDisciplineWithoutCurriculumOrEnrollments() {
        Discipline discipline = new Discipline("ES-201", "Programação Modular", 4, "course-1");
        when(disciplineRepository.findById("d-1")).thenReturn(Optional.of(discipline));
        when(curriculumRepository.existsByOfferingsDisciplineId("d-1")).thenReturn(false);
        when(enrollmentRepository.existsByDisciplineId("d-1")).thenReturn(false);

        disciplineService.delete("d-1");

        verify(disciplineRepository).delete(discipline);
    }

    @Test
    void updatingUnknownDisciplineThrowsNotFound() {
        when(disciplineRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> disciplineService.update("missing",
                new DisciplineRequest("ES-201", "Programação Modular", 4, "course-1")))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Disciplina não encontrada.");
    }
}
