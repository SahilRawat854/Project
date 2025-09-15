package com.bikerental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * JPA configuration for the bike rental application.
 * Enables JPA auditing for automatic created/updated timestamps and auditor tracking.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@EnableJpaRepositories(basePackages = "com.bikerental.repository")
public class JpaConfig {

    /**
     * Provides the current auditor for JPA auditing.
     * Returns the current authenticated user's email or "system" for system operations.
     * 
     * @return AuditorAware implementation that provides the current user
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication == null || !authentication.isAuthenticated() || 
                    "anonymousUser".equals(authentication.getPrincipal())) {
                    return Optional.of("system");
                }
                return Optional.of(authentication.getName());
            } catch (Exception e) {
                // Fallback to system in case of any security context issues
                return Optional.of("system");
            }
        };
    }
}