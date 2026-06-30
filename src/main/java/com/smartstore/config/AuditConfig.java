package com.smartstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * ============================================================
 *  JPA AUDITING CONFIGURATION
 * ============================================================
 *
 *  AuditorAware<String> tells Spring Data JPA WHO is making
 *  the change — used to fill @CreatedBy and @LastModifiedBy
 *  fields automatically on every save/update.
 *
 *  We pull the current user's email from the SecurityContext
 *  (which was populated by JwtAuthenticationFilter).
 *
 *  The bean name "auditorAwareImpl" matches what we declared in:
 *    @EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
 */
@Configuration
public class AuditConfig {

    @Bean(name = "auditorAwareImpl")
    public AuditorAware<String> auditorAware() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            // Not authenticated (e.g., public endpoint or system task)
            if (authentication == null || !authentication.isAuthenticated()
                    || "anonymousUser".equals(authentication.getPrincipal())) {
                return Optional.of("system");
            }

            return Optional.of(authentication.getName()); // returns email
        };
    }
}
