package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Course;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends MongoRepository<Course, String> {

    List<Course> findAllByOrderByNameAsc();

    Optional<Course> findByName(String name);

    boolean existsByName(String name);
}
