package dev.joaomario.enrollment.dto.curriculum;

import java.util.List;

public record CurriculumResponse(String id, String semester, PeriodResponse period,
                                 List<OfferingResponse> offerings) {
}
