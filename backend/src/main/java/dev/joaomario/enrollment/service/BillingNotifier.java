package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.billing.BillingNotificationResponse;
import dev.joaomario.enrollment.model.BillingNotification;
import dev.joaomario.enrollment.model.BillingReason;
import dev.joaomario.enrollment.model.Curriculum;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.Enrollment;
import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.repository.BillingNotificationRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BillingNotifier {

    private static final Logger log = LoggerFactory.getLogger(BillingNotifier.class);

    private final BillingNotificationRepository billingNotificationRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final DisciplineRepository disciplineRepository;
    private final StudentRepository studentRepository;
    private final Clock clock;

    public BillingNotifier(BillingNotificationRepository billingNotificationRepository,
                           EnrollmentRepository enrollmentRepository, DisciplineRepository disciplineRepository,
                           StudentRepository studentRepository, Clock clock) {
        this.billingNotificationRepository = billingNotificationRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.disciplineRepository = disciplineRepository;
        this.studentRepository = studentRepository;
        this.clock = clock;
    }

    public void notifyEnrollmentChanged(String studentId, Curriculum curriculum) {
        send(studentId, curriculum, EnrollmentStatus.ACTIVE, BillingReason.ENROLLMENT_CHANGED);
    }

    public void notifyEnrollmentClosed(String studentId, Curriculum curriculum) {
        send(studentId, curriculum, EnrollmentStatus.CONFIRMED, BillingReason.ENROLLMENT_CLOSED);
    }

    public List<BillingNotificationResponse> listSent() {
        List<BillingNotification> notifications = billingNotificationRepository.findAllByOrderBySentAtDesc();
        Map<String, Student> students = studentRepository
                .findAllById(notifications.stream().map(BillingNotification::getStudentId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
        return notifications.stream()
                .map(notification -> toResponse(notification, students.get(notification.getStudentId())))
                .toList();
    }

    private void send(String studentId, Curriculum curriculum, EnrollmentStatus billedStatus, BillingReason reason) {
        List<Enrollment> billedEnrollments = enrollmentRepository.findByStudentIdAndCurriculumIdAndStatus(studentId,
                curriculum.getId(), billedStatus);
        List<Discipline> disciplines = disciplineRepository
                .findAllById(billedEnrollments.stream().map(Enrollment::getDisciplineId).toList()).stream()
                .sorted(Comparator.comparing(Discipline::getCode))
                .toList();
        List<String> disciplineCodes = disciplines.stream().map(Discipline::getCode).toList();
        int totalCredits = disciplines.stream().mapToInt(Discipline::getCredits).sum();
        billingNotificationRepository.save(new BillingNotification(studentId, curriculum.getId(),
                curriculum.getSemester(), disciplineCodes, totalCredits, reason, Instant.now(clock)));
        log.info("Sistema de cobranças notificado: aluno {} no semestre {} com {} créditos ({}).",
                registrationNumberOf(studentId), curriculum.getSemester(), totalCredits, reason);
    }

    private String registrationNumberOf(String studentId) {
        return studentRepository.findById(studentId).map(Student::getRegistrationNumber).orElse(studentId);
    }

    private BillingNotificationResponse toResponse(BillingNotification notification, Student student) {
        return new BillingNotificationResponse(notification.getId(), student.getName(),
                student.getRegistrationNumber(), notification.getSemester(), notification.getDisciplineCodes(),
                notification.getTotalCredits(), notification.getReason(), notification.getSentAt());
    }
}
