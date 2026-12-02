package dev.joaomario.enrollment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.seed")
public record SeedProperties(String secretaryPassword, boolean demoData, String demoPassword) {
}
