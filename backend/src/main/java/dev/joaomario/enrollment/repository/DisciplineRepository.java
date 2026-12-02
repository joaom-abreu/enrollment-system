package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Discipline;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplineRepository extends MongoRepository<Discipline, String> {

    List<Discipline> findAllByOrderByCodeAsc();

    List<Discipline> findByCourseIdOrderByCodeAsc(String courseId);

    boolean existsByCode(String code);

    boolean existsByCourseId(String courseId);

    long countByCourseId(String courseId);
}
