package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.course.CourseRequest;
import dev.joaomario.enrollment.dto.course.CourseResponse;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private static final String NOT_FOUND_MESSAGE = "Curso não encontrado.";
    private static final String DUPLICATE_NAME_MESSAGE = "Já existe um curso com este nome.";
    private static final String HAS_DISCIPLINES_MESSAGE = "Não é possível excluir um curso que tem disciplinas.";
    private static final String HAS_STUDENTS_MESSAGE = "Não é possível excluir um curso que tem alunos.";
    private static final String NAME_FIELD = "name";

    private final CourseRepository courseRepository;
    private final DisciplineRepository disciplineRepository;
    private final StudentRepository studentRepository;

    public CourseService(CourseRepository courseRepository, DisciplineRepository disciplineRepository,
                         StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.disciplineRepository = disciplineRepository;
        this.studentRepository = studentRepository;
    }

    public List<CourseResponse> list() {
        return courseRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    public CourseResponse create(CourseRequest request) {
        String name = request.name().trim();
        ensureNameIsFree(name);
        Course course = courseRepository.save(new Course(name, request.credits()));
        return toResponse(course);
    }

    public CourseResponse update(String id, CourseRequest request) {
        Course course = findCourse(id);
        String name = request.name().trim();
        if (!name.equals(course.getName())) {
            ensureNameIsFree(name);
        }
        course.setName(name);
        course.setCredits(request.credits());
        return toResponse(courseRepository.save(course));
    }

    public void delete(String id) {
        Course course = findCourse(id);
        if (disciplineRepository.existsByCourseId(id)) {
            throw new BusinessRuleException(HAS_DISCIPLINES_MESSAGE);
        }
        if (studentRepository.existsByCourseId(id)) {
            throw new BusinessRuleException(HAS_STUDENTS_MESSAGE);
        }
        courseRepository.delete(course);
    }

    private Course findCourse(String id) {
        return courseRepository.findById(id).orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE));
    }

    private void ensureNameIsFree(String name) {
        if (courseRepository.existsByName(name)) {
            throw new BusinessRuleException(DUPLICATE_NAME_MESSAGE, NAME_FIELD);
        }
    }

    private CourseResponse toResponse(Course course) {
        long disciplineCount = disciplineRepository.countByCourseId(course.getId());
        return new CourseResponse(course.getId(), course.getName(), course.getCredits(), disciplineCount);
    }
}
