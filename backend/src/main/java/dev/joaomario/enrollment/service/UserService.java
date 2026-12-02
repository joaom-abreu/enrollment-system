package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.model.User;
import dev.joaomario.enrollment.repository.ProfessorRepository;
import dev.joaomario.enrollment.repository.SecretaryRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;
    private final SecretaryRepository secretaryRepository;

    public UserService(StudentRepository studentRepository, ProfessorRepository professorRepository,
                       SecretaryRepository secretaryRepository) {
        this.studentRepository = studentRepository;
        this.professorRepository = professorRepository;
        this.secretaryRepository = secretaryRepository;
    }

    public Optional<User> findByUsername(String username) {
        return studentRepository.findByUsername(username)
                .map(User.class::cast)
                .or(() -> professorRepository.findByUsername(username))
                .or(() -> secretaryRepository.findByUsername(username));
    }

    public boolean isUsernameTaken(String username) {
        return studentRepository.existsByUsername(username)
                || professorRepository.existsByUsername(username)
                || secretaryRepository.existsByUsername(username);
    }
}
