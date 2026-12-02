package dev.joaomario.enrollment.dto.auth;

public record LoginResponse(String token, UserSummaryResponse user) {
}
