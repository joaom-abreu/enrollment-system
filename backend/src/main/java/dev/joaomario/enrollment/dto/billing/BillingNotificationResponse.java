package dev.joaomario.enrollment.dto.billing;

import dev.joaomario.enrollment.model.BillingReason;

import java.time.Instant;
import java.util.List;

public record BillingNotificationResponse(String id, String studentName, String registrationNumber, String semester,
                                          List<String> disciplineCodes, int totalCredits, BillingReason reason,
                                          Instant sentAt) {
}
