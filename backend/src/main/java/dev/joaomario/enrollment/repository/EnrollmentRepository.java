package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Enrollment;
import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.EnrollmentType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Collection;
import java.util.List;

public interface EnrollmentRepository extends MongoRepository<Enrollment, String> {

    List<Enrollment> findByStudentId(String studentId);

    List<Enrollment> findByStudentIdAndCurriculumId(String studentId, String curriculumId);

    List<Enrollment> findByCurriculumIdAndStatus(String curriculumId, EnrollmentStatus status);

    List<Enrollment> findByCurriculumIdAndDisciplineIdAndStatusIn(String curriculumId, String disciplineId,
                                                                  Collection<EnrollmentStatus> statuses);

    List<Enrollment> findByStudentIdAndCurriculumIdAndStatus(String studentId, String curriculumId,
                                                             EnrollmentStatus status);

    long countByCurriculumIdAndDisciplineIdAndStatus(String curriculumId, String disciplineId,
                                                     EnrollmentStatus status);

    long countByCurriculumIdAndDisciplineIdAndStatusIn(String curriculumId, String disciplineId,
                                                       Collection<EnrollmentStatus> statuses);

    long countByStudentIdAndCurriculumIdAndTypeAndStatus(String studentId, String curriculumId, EnrollmentType type,
                                                         EnrollmentStatus status);

    boolean existsByStudentIdAndCurriculumIdAndDisciplineIdAndStatus(String studentId, String curriculumId,
                                                                     String disciplineId, EnrollmentStatus status);

    boolean existsByCurriculumIdAndDisciplineIdAndStatus(String curriculumId, String disciplineId,
                                                         EnrollmentStatus status);

    boolean existsByStudentId(String studentId);

    boolean existsByDisciplineId(String disciplineId);
}
