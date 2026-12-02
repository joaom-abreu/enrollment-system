package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.professor.ProfessorCreateRequest;
import dev.joaomario.enrollment.dto.professor.ProfessorResponse;
import dev.joaomario.enrollment.dto.professor.ProfessorUpdateRequest;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.ProfessorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class ProfessorService {

    private static final String NOT_FOUND_MESSAGE = "Professor não encontrado.";
    private static final String USERNAME_TAKEN_MESSAGE = "Este nome de usuário já está em uso.";
    private static final String HAS_OFFERINGS_MESSAGE = "Não é possível excluir um professor com ofertas em algum currículo.";
    private static final String USERNAME_FIELD = "username";

    private final ProfessorRepository professorRepository;
    private final CurriculumRepository curriculumRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public ProfessorService(ProfessorRepository professorRepository, CurriculumRepository curriculumRepository,
                            UserService userService, PasswordEncoder passwordEncoder, Clock clock) {
        this.professorRepository = professorRepository;
        this.curriculumRepository = curriculumRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    public List<ProfessorResponse> list() {
        return professorRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    public ProfessorResponse create(ProfessorCreateRequest request) {
        if (userService.isUsernameTaken(request.username())) {
            throw new BusinessRuleException(USERNAME_TAKEN_MESSAGE, USERNAME_FIELD);
        }
        Professor professor = new Professor(request.username(), passwordEncoder.encode(request.password()),
                request.name().trim(), Instant.now(clock));
        return toResponse(professorRepository.save(professor));
    }

    public ProfessorResponse update(String id, ProfessorUpdateRequest request) {
        Professor professor = findProfessor(id);
        professor.setName(request.name().trim());
        if (request.password() != null && !request.password().isBlank()) {
            professor.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return toResponse(professorRepository.save(professor));
    }

    public void delete(String id) {
        Professor professor = findProfessor(id);
        if (curriculumRepository.existsByOfferingsProfessorId(id)) {
            throw new BusinessRuleException(HAS_OFFERINGS_MESSAGE);
        }
        professorRepository.delete(professor);
    }

    private Professor findProfessor(String id) {
        return professorRepository.findById(id).orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE));
    }

    private ProfessorResponse toResponse(Professor professor) {
        return new ProfessorResponse(professor.getId(), professor.getUsername(), professor.getName());
    }
}
