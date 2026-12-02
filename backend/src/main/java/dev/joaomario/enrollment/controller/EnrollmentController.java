package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.dto.enrollment.EnrollmentRequest;
import dev.joaomario.enrollment.dto.enrollment.EnrollmentResponse;
import dev.joaomario.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.enroll(request);
    }

    @GetMapping("/me")
    public List<EnrollmentResponse> listMine(@RequestParam(required = false) String curriculumId) {
        return enrollmentService.listMine(curriculumId);
    }

    @PatchMapping("/{id}/cancel")
    public EnrollmentResponse cancel(@PathVariable String id) {
        return enrollmentService.cancel(id);
    }
}
