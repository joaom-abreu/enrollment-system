package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.Secretary;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SecretaryRepository extends MongoRepository<Secretary, String> {

    Optional<Secretary> findByUsername(String username);

    boolean existsByUsername(String username);
}
