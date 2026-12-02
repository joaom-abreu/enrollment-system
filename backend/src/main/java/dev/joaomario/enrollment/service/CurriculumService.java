package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.curriculum.CloseResultResponse;
import dev.joaomario.enrollment.dto.curriculum.CurriculumCreateRequest;
import dev.joaomario.enrollment.dto.curriculum.CurriculumResponse;
import dev.joaomario.enrollment.dto.curriculum.CurriculumSummaryResponse;
import dev.joaomario.enrollment.dto.curriculum.OfferingRequest;
import dev.joaomario.enrollment.dto.curriculum.OfferingResponse;
import dev.joaomario.enrollment.dto.curriculum.PeriodRequest;
import dev.joaomario.enrollment.dto.curriculum.PeriodResponse;
import dev.joaomario.enrollment.dto.professor.ProfessorOfferingResponse;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Curriculum;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.Enrollment;
import dev.joaomario.enrollment.model.EnrollmentPeriod;
import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.Offering;
import dev.joaomario.enrollment.model.OfferingStatus;
import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import dev.joaomario.enrollment.repository.ProfessorRepository;
import dev.joaomario.enrollment.security.CurrentUserProvider;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CurriculumService {

    private static final String NOT_FOUND_MESSAGE = "Currículo não encontrado.";
    private static final String NONE_REGISTERED_MESSAGE = "Nenhum currículo cadastrado.";
    private static final String DUPLICATE_SEMESTER_MESSAGE = "Já existe um currículo para este semestre.";
    private static final String DISCIPLINE_NOT_FOUND_MESSAGE = "Disciplina não encontrada.";
    private static final String PROFESSOR_NOT_FOUND_MESSAGE = "Professor não encontrado.";
    private static final String HAS_ACTIVE_ENROLLMENTS_MESSAGE =
            "Não é possível remover uma oferta com matrículas ativas.";
    private static final String SEMESTER_FIELD = "semester";
    private static final List<EnrollmentStatus> COUNTED_STATUSES = List.of(EnrollmentStatus.ACTIVE,
            EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED);

    private final CurriculumRepository curriculumRepository;
    private final DisciplineRepository disciplineRepository;
    private final ProfessorRepository professorRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final BillingNotifier billingNotifier;
    private final CurrentUserProvider currentUserProvider;
    private final Clock clock;

    public CurriculumService(CurriculumRepository curriculumRepository, DisciplineRepository disciplineRepository,
                             ProfessorRepository professorRepository, EnrollmentRepository enrollmentRepository,
                             BillingNotifier billingNotifier, CurrentUserProvider currentUserProvider, Clock clock) {
        this.curriculumRepository = curriculumRepository;
        this.disciplineRepository = disciplineRepository;
        this.professorRepository = professorRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.billingNotifier = billingNotifier;
        this.currentUserProvider = currentUserProvider;
        this.clock = clock;
    }

    public List<CurriculumSummaryResponse> list() {
        LocalDate today = LocalDate.now(clock);
        return curriculumRepository.findAllByOrderBySemesterDesc().stream()
                .map(curriculum -> toSummary(curriculum, today))
                .toList();
    }

    public CurriculumResponse getCurrent() {
        LocalDate today = LocalDate.now(clock);
        List<Curriculum> curricula = curriculumRepository.findAllByOrderBySemesterDesc();
        Curriculum current = curricula.stream()
                .filter(curriculum -> curriculum.isEnrollmentOpen(today))
                .findFirst()
                .orElseGet(() -> curricula.stream()
                        .findFirst()
                        .orElseThrow(() -> new NotFoundException(NONE_REGISTERED_MESSAGE)));
        return toResponse(current);
    }

    public CurriculumResponse get(String id) {
        return toResponse(findCurriculum(id));
    }

    public CurriculumResponse create(CurriculumCreateRequest request) {
        if (curriculumRepository.existsBySemester(request.semester())) {
            throw new BusinessRuleException(DUPLICATE_SEMESTER_MESSAGE, SEMESTER_FIELD);
        }
        EnrollmentPeriod period = new EnrollmentPeriod(request.startDate(), request.endDate());
        Curriculum curriculum = new Curriculum(request.semester(), period, Instant.now(clock));
        return toResponse(curriculumRepository.save(curriculum));
    }

    public CurriculumResponse reschedule(String id, PeriodRequest request) {
        Curriculum curriculum = findCurriculum(id);
        curriculum.getEnrollmentPeriod().reschedule(request.startDate(), request.endDate());
        return toResponse(curriculumRepository.save(curriculum));
    }

    public CurriculumResponse addOffering(String id, OfferingRequest request) {
        Curriculum curriculum = findCurriculum(id);
        Discipline discipline = disciplineRepository.findById(request.disciplineId())
                .orElseThrow(() -> new NotFoundException(DISCIPLINE_NOT_FOUND_MESSAGE));
        Professor professor = professorRepository.findById(request.professorId())
                .orElseThrow(() -> new NotFoundException(PROFESSOR_NOT_FOUND_MESSAGE));
        curriculum.addOffering(discipline.getId(), professor.getId());
        return toResponse(curriculumRepository.save(curriculum));
    }

    public void removeOffering(String id, String disciplineId) {
        Curriculum curriculum = findCurriculum(id);
        if (enrollmentRepository.existsByCurriculumIdAndDisciplineIdAndStatus(id, disciplineId,
                EnrollmentStatus.ACTIVE)) {
            throw new BusinessRuleException(HAS_ACTIVE_ENROLLMENTS_MESSAGE);
        }
        curriculum.removeOffering(disciplineId);
        curriculumRepository.save(curriculum);
    }

    public CloseResultResponse close(String id) {
        Curriculum curriculum = findCurriculum(id);
        List<Enrollment> activeEnrollments = enrollmentRepository.findByCurriculumIdAndStatus(id,
                EnrollmentStatus.ACTIVE);
        Map<String, Long> activeByDiscipline = activeEnrollments.stream()
                .collect(Collectors.groupingBy(Enrollment::getDisciplineId, Collectors.counting()));
        curriculum.closeEnrollment(activeByDiscipline, LocalDate.now(clock), Instant.now(clock));
        curriculumRepository.save(curriculum);
        for (Enrollment enrollment : activeEnrollments) {
            applyResult(enrollment, curriculum);
        }
        enrollmentRepository.saveAll(activeEnrollments);
        List<String> studentIds = activeEnrollments.stream().map(Enrollment::getStudentId).distinct().toList();
        for (String studentId : studentIds) {
            billingNotifier.notifyEnrollmentClosed(studentId, curriculum);
        }
        return new CloseResultResponse(curriculum.getSemester(), countOfferings(curriculum, OfferingStatus.ACTIVE),
                countOfferings(curriculum, OfferingStatus.CANCELLED), studentIds.size());
    }

    public List<ProfessorOfferingResponse> listProfessorOfferings() {
        String professorId = currentUserProvider.getCurrentUser().getId();
        List<Curriculum> curricula = curriculumRepository.findByOfferingsProfessorIdOrderBySemesterDesc(professorId);
        List<ProfessorOfferingResponse> responses = new ArrayList<>();
        for (Curriculum curriculum : curricula) {
            List<Offering> taught = curriculum.getOfferings().stream()
                    .filter(offering -> offering.isTaughtBy(professorId))
                    .toList();
            Map<String, Discipline> disciplines = disciplineRepository
                    .findAllById(taught.stream().map(Offering::getDisciplineId).toList()).stream()
                    .collect(Collectors.toMap(Discipline::getId, Function.identity()));
            for (Offering offering : taught) {
                responses.add(toProfessorOfferingResponse(curriculum, offering,
                        disciplines.get(offering.getDisciplineId())));
            }
        }
        responses.sort(Comparator.comparing(ProfessorOfferingResponse::semester).reversed()
                .thenComparing(ProfessorOfferingResponse::code));
        return responses;
    }

    private ProfessorOfferingResponse toProfessorOfferingResponse(Curriculum curriculum, Offering offering,
                                                                  Discipline discipline) {
        return new ProfessorOfferingResponse(curriculum.getId(), curriculum.getSemester(), offering.getDisciplineId(),
                discipline.getCode(), discipline.getName(), offering.getStatus(),
                countEnrolled(curriculum.getId(), offering.getDisciplineId()));
    }

    private long countEnrolled(String curriculumId, String disciplineId) {
        return enrollmentRepository.countByCurriculumIdAndDisciplineIdAndStatusIn(curriculumId, disciplineId,
                COUNTED_STATUSES);
    }

    private void applyResult(Enrollment enrollment, Curriculum curriculum) {
        boolean offeringIsActive = curriculum.findOffering(enrollment.getDisciplineId())
                .map(offering -> offering.getStatus() == OfferingStatus.ACTIVE)
                .orElse(false);
        if (offeringIsActive) {
            enrollment.confirm();
        } else {
            enrollment.markDisciplineCancelled();
        }
    }

    private long countOfferings(Curriculum curriculum, OfferingStatus status) {
        return curriculum.getOfferings().stream().filter(offering -> offering.getStatus() == status).count();
    }

    private Curriculum findCurriculum(String id) {
        return curriculumRepository.findById(id).orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE));
    }

    private CurriculumSummaryResponse toSummary(Curriculum curriculum, LocalDate today) {
        EnrollmentPeriod period = curriculum.getEnrollmentPeriod();
        return new CurriculumSummaryResponse(curriculum.getId(), curriculum.getSemester(), period.getStartDate(),
                period.getEndDate(), period.statusOn(today), curriculum.getOfferings().size());
    }

    private CurriculumResponse toResponse(Curriculum curriculum) {
        EnrollmentPeriod period = curriculum.getEnrollmentPeriod();
        PeriodResponse periodResponse = new PeriodResponse(period.getStartDate(), period.getEndDate(),
                period.statusOn(LocalDate.now(clock)), period.getClosedAt());
        List<Offering> offerings = curriculum.getOfferings();
        Map<String, Discipline> disciplines = disciplineRepository
                .findAllById(offerings.stream().map(Offering::getDisciplineId).toList()).stream()
                .collect(Collectors.toMap(Discipline::getId, Function.identity()));
        Map<String, Professor> professors = professorRepository
                .findAllById(offerings.stream().map(Offering::getProfessorId).toList()).stream()
                .collect(Collectors.toMap(Professor::getId, Function.identity()));
        List<OfferingResponse> offeringResponses = offerings.stream()
                .map(offering -> toOfferingResponse(curriculum.getId(), offering,
                        disciplines.get(offering.getDisciplineId()), professors.get(offering.getProfessorId())))
                .sorted(Comparator.comparing(OfferingResponse::code))
                .toList();
        return new CurriculumResponse(curriculum.getId(), curriculum.getSemester(), periodResponse, offeringResponses);
    }

    private OfferingResponse toOfferingResponse(String curriculumId, Offering offering, Discipline discipline,
                                                Professor professor) {
        long enrolledStudents = countEnrolled(curriculumId, offering.getDisciplineId());
        long vacancies = Math.max(0, Offering.MAX_STUDENTS - enrolledStudents);
        return new OfferingResponse(offering.getDisciplineId(), discipline.getCode(), discipline.getName(),
                discipline.getCredits(), offering.getProfessorId(), professor.getName(), offering.getStatus(),
                enrolledStudents, vacancies);
    }
}
