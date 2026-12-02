package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Curriculum;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CurriculumRepository extends MongoRepository<Curriculum, String> {

    List<Curriculum> findAllByOrderBySemesterDesc();

    List<Curriculum> findByOfferingsProfessorIdOrderBySemesterDesc(String professorId);

    boolean existsBySemester(String semester);

    boolean existsByOfferingsDisciplineId(String disciplineId);

    boolean existsByOfferingsProfessorId(String professorId);
}
