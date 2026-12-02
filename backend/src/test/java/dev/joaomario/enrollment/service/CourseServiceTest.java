package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.course.CourseRequest;
import dev.joaomario.enrollment.dto.course.CourseResponse;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private DisciplineRepository disciplineRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void createsCourseWithTrimmedName() {
        when(courseRepository.existsByName("Engenharia de Software")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CourseResponse response = courseService.create(new CourseRequest("  Engenharia de Software  ", 240));

        assertThat(response.name()).isEqualTo("Engenharia de Software");
        assertThat(response.credits()).isEqualTo(240);
    }

    @Test
    void rejectsDuplicateNameOnCreateWithFieldError() {
        when(courseRepository.existsByName("Engenharia de Software")).thenReturn(true);

        assertThatThrownBy(() -> courseService.create(new CourseRequest("Engenharia de Software", 240)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Já existe um curso com este nome.")
                .extracting("field").isEqualTo("name");
        verify(courseRepository, never()).save(any());
    }

    @Test
    void rejectsRenameToAnExistingName() {
        Course course = new Course("Ciência da Computação", 240);
        when(courseRepository.findById("course-2")).thenReturn(Optional.of(course));
        when(courseRepository.existsByName("Engenharia de Software")).thenReturn(true);

        assertThatThrownBy(() -> courseService.update("course-2", new CourseRequest("Engenharia de Software", 240)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void updateKeepingTheSameNameDoesNotCheckDuplicates() {
        Course course = new Course("Engenharia de Software", 240);
        when(courseRepository.findById("course-1")).thenReturn(Optional.of(course));
        when(courseRepository.save(course)).thenReturn(course);

        CourseResponse response = courseService.update("course-1", new CourseRequest("Engenharia de Software", 200));

        assertThat(response.credits()).isEqualTo(200);
        verify(courseRepository, never()).existsByName(any());
    }

    @Test
    void listIncludesDisciplineCount() {
        Course course = new Course("Engenharia de Software", 240);
        when(courseRepository.findAllByOrderByNameAsc()).thenReturn(List.of(course));
        when(disciplineRepository.countByCourseId(course.getId())).thenReturn(8L);

        assertThat(courseService.list()).extracting(CourseResponse::disciplineCount).containsExactly(8L);
    }

    @Test
    void rejectsDeletingCourseWithDisciplines() {
        Course course = new Course("Engenharia de Software", 240);
        when(courseRepository.findById("course-1")).thenReturn(Optional.of(course));
        when(disciplineRepository.existsByCourseId("course-1")).thenReturn(true);

        assertThatThrownBy(() -> courseService.delete("course-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Não é possível excluir um curso que tem disciplinas.");
        verify(courseRepository, never()).delete(any());
    }

    @Test
    void rejectsDeletingCourseWithStudents() {
        Course course = new Course("Engenharia de Software", 240);
        when(courseRepository.findById("course-1")).thenReturn(Optional.of(course));
        when(disciplineRepository.existsByCourseId("course-1")).thenReturn(false);
        when(studentRepository.existsByCourseId("course-1")).thenReturn(true);

        assertThatThrownBy(() -> courseService.delete("course-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Não é possível excluir um curso que tem alunos.");
        verify(courseRepository, never()).delete(any());
    }

    @Test
    void deletesCourseWithoutDisciplinesOrStudents() {
        Course course = new Course("Ciência da Computação", 240);
        when(courseRepository.findById("course-2")).thenReturn(Optional.of(course));
        when(disciplineRepository.existsByCourseId("course-2")).thenReturn(false);
        when(studentRepository.existsByCourseId("course-2")).thenReturn(false);

        courseService.delete("course-2");

        verify(courseRepository).delete(course);
    }

    @Test
    void deletingUnknownCourseThrowsNotFound() {
        when(courseRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.delete("missing"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Curso não encontrado.");
    }
}
