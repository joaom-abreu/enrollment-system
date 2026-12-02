package dev.joaomario.enrollment.security;

import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.User;
import dev.joaomario.enrollment.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    private static final String USER_NOT_FOUND_MESSAGE = "Usuário não encontrado.";

    private final UserService userService;

    public CurrentUserProvider(UserService userService) {
        this.userService = userService;
    }

    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new NotFoundException(USER_NOT_FOUND_MESSAGE));
    }
}
