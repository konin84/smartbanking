package com.digitalpartner.bankingapp.auth.config;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider") // Activate auditing
public class JpaAuditConfig {

    // This Bean tells Spring Security HOW to get the current user's identifier (email/username)
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                // If no user is logged in (e.g., a system process), return a default value
                return Optional.of("system");
            }
            // Return the username of the logged-in user
            return Optional.of(authentication.getName());
        };
    }
}