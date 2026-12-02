package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.dto.professor.ProfessorCreateRequest;
import dev.joaomario.enrollment.dto.professor.ProfessorOfferingResponse;
import dev.joaomario.enrollment.dto.professor.ProfessorResponse;
import dev.joaomario.enrollment.dto.professor.ProfessorUpdateRequest;
import dev.joaomario.enrollment.service.CurriculumService;
import dev.joaomario.enrollment.service.ProfessorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/professors")
public class ProfessorController {

    private final ProfessorService professorService;
    private final CurriculumService curriculumService;

    public ProfessorController(ProfessorService professorService, CurriculumService curriculumService) {
        this.professorService = professorService;
        this.curriculumService = curriculumService;
    }

    @GetMapping
    public List<ProfessorResponse> list() {
        return professorService.list();
    }

    @GetMapping("/me/offerings")
    public List<ProfessorOfferingResponse> myOfferings() {
        return curriculumService.listProfessorOfferings();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorResponse create(@Valid @RequestBody ProfessorCreateRequest request) {
        return professorService.create(request);
    }

    @PutMapping("/{id}")
    public ProfessorResponse update(@PathVariable String id, @Valid @RequestBody ProfessorUpdateRequest request) {
        return professorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        professorService.delete(id);
    }
}
