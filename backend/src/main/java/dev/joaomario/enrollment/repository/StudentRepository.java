package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface StudentRepository extends MongoRepository<Student, String> {

    Optional<Student> findByUsername(String username);

    boolean existsByUsername(String username);
}
