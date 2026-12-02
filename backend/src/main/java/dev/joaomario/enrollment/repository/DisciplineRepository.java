package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Discipline;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DisciplineRepository extends MongoRepository<Discipline, String> {

    List<Discipline> findAllByOrderByCodeAsc();

    List<Discipline> findByCourseIdOrderByCodeAsc(String courseId);

    Optional<Discipline> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCourseId(String courseId);

    long countByCourseId(String courseId);
}
