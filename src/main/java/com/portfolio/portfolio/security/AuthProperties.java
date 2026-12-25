package com.portfolio.portfolio.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("app.auth")
public record AuthProperties(
        @NotBlank String adminEmail,
        @NotBlank @Size(min = 8, max = 72) String adminPassword,
        @NotBlank @Size(min = 32) String jwtSecret,
        @NotNull Duration accessTtl,
        @NotNull Duration refreshTtl,
        boolean cookieSecure) {
}
