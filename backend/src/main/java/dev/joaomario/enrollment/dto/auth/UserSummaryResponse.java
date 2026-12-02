package dev.joaomario.enrollment.dto.auth;

import dev.joaomario.enrollment.model.Role;

public record UserSummaryResponse(String id, String username, String name, Role role) {
}
