package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.dto.curriculum.CloseResultResponse;
import dev.joaomario.enrollment.dto.curriculum.CurriculumCreateRequest;
import dev.joaomario.enrollment.dto.curriculum.CurriculumResponse;
import dev.joaomario.enrollment.dto.curriculum.CurriculumSummaryResponse;
import dev.joaomario.enrollment.dto.curriculum.OfferingRequest;
import dev.joaomario.enrollment.dto.curriculum.PeriodRequest;
import dev.joaomario.enrollment.dto.roster.RosterEntryResponse;
import dev.joaomario.enrollment.service.CurriculumService;
import dev.joaomario.enrollment.service.EnrollmentService;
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
@RequestMapping("/api/curricula")
public class CurriculumController {

    private final CurriculumService curriculumService;
    private final EnrollmentService enrollmentService;

    public CurriculumController(CurriculumService curriculumService, EnrollmentService enrollmentService) {
        this.curriculumService = curriculumService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public List<CurriculumSummaryResponse> list() {
        return curriculumService.list();
    }

    @GetMapping("/current")
    public CurriculumResponse current() {
        return curriculumService.getCurrent();
    }

    @GetMapping("/{id}")
    public CurriculumResponse get(@PathVariable String id) {
        return curriculumService.get(id);
    }

    @GetMapping("/{id}/offerings/{disciplineId}/students")
    public List<RosterEntryResponse> roster(@PathVariable String id, @PathVariable String disciplineId) {
        return enrollmentService.listRoster(id, disciplineId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CurriculumResponse create(@Valid @RequestBody CurriculumCreateRequest request) {
        return curriculumService.create(request);
    }

    @PutMapping("/{id}/period")
    public CurriculumResponse reschedule(@PathVariable String id, @Valid @RequestBody PeriodRequest request) {
        return curriculumService.reschedule(id, request);
    }

    @PostMapping("/{id}/offerings")
    @ResponseStatus(HttpStatus.CREATED)
    public CurriculumResponse addOffering(@PathVariable String id, @Valid @RequestBody OfferingRequest request) {
        return curriculumService.addOffering(id, request);
    }

    @PostMapping("/{id}/close")
    public CloseResultResponse close(@PathVariable String id) {
        return curriculumService.close(id);
    }

    @DeleteMapping("/{id}/offerings/{disciplineId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeOffering(@PathVariable String id, @PathVariable String disciplineId) {
        curriculumService.removeOffering(id, disciplineId);
    }
}
