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
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DisciplineService {

    private static final String NOT_FOUND_MESSAGE = "Disciplina não encontrada.";
    private static final String COURSE_NOT_FOUND_MESSAGE = "Curso não encontrado.";
    private static final String DUPLICATE_CODE_MESSAGE = "Já existe uma disciplina com este código.";
    private static final String IN_CURRICULUM_MESSAGE = "Não é possível excluir uma disciplina que está em algum currículo.";
    private static final String HAS_ENROLLMENTS_MESSAGE = "Esta disciplina tem matrículas e não pode ser excluída.";
    private static final String CODE_FIELD = "code";

    private final DisciplineRepository disciplineRepository;
    private final CourseRepository courseRepository;
    private final CurriculumRepository curriculumRepository;
    private final EnrollmentRepository enrollmentRepository;

    public DisciplineService(DisciplineRepository disciplineRepository, CourseRepository courseRepository,
                             CurriculumRepository curriculumRepository, EnrollmentRepository enrollmentRepository) {
        this.disciplineRepository = disciplineRepository;
        this.courseRepository = courseRepository;
        this.curriculumRepository = curriculumRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<DisciplineResponse> list(String courseId) {
        List<Discipline> disciplines = courseId == null
                ? disciplineRepository.findAllByOrderByCodeAsc()
                : disciplineRepository.findByCourseIdOrderByCodeAsc(courseId);
        Map<String, String> courseNames = courseRepository.findAll().stream()
                .collect(Collectors.toMap(Course::getId, Course::getName));
        return disciplines.stream()
                .map(discipline -> toResponse(discipline, courseNames.get(discipline.getCourseId())))
                .toList();
    }

    public DisciplineResponse create(DisciplineRequest request) {
        String code = normalizeCode(request.code());
        ensureCodeIsFree(code);
        Course course = findCourse(request.courseId());
        Discipline discipline = new Discipline(code, request.name().trim(), request.credits(), course.getId());
        return toResponse(disciplineRepository.save(discipline), course.getName());
    }

    public DisciplineResponse update(String id, DisciplineRequest request) {
        Discipline discipline = findDiscipline(id);
        String code = normalizeCode(request.code());
        if (!code.equals(discipline.getCode())) {
            ensureCodeIsFree(code);
        }
        Course course = findCourse(request.courseId());
        discipline.setCode(code);
        discipline.setName(request.name().trim());
        discipline.setCredits(request.credits());
        discipline.setCourseId(course.getId());
        return toResponse(disciplineRepository.save(discipline), course.getName());
    }

    public void delete(String id) {
        Discipline discipline = findDiscipline(id);
        if (curriculumRepository.existsByOfferingsDisciplineId(id)) {
            throw new BusinessRuleException(IN_CURRICULUM_MESSAGE);
        }
        if (enrollmentRepository.existsByDisciplineId(id)) {
            throw new BusinessRuleException(HAS_ENROLLMENTS_MESSAGE);
        }
        disciplineRepository.delete(discipline);
    }

    private Discipline findDiscipline(String id) {
        return disciplineRepository.findById(id).orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE));
    }

    private Course findCourse(String courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException(COURSE_NOT_FOUND_MESSAGE));
    }

    private void ensureCodeIsFree(String code) {
        if (disciplineRepository.existsByCode(code)) {
            throw new BusinessRuleException(DUPLICATE_CODE_MESSAGE, CODE_FIELD);
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private DisciplineResponse toResponse(Discipline discipline, String courseName) {
        return new DisciplineResponse(discipline.getId(), discipline.getCode(), discipline.getName(),
                discipline.getCredits(), discipline.getCourseId(), courseName);
    }
}
