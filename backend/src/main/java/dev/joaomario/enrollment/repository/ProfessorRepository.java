package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Professor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProfessorRepository extends MongoRepository<Professor, String> {

    Optional<Professor> findByUsername(String username);

    boolean existsByUsername(String username);

    List<Professor> findAllByOrderByNameAsc();
}
